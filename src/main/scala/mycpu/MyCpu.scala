package mycpu

import chisel3._
import chisel3.util._
import chisel3.util.experimental.loadMemoryFromFile

class MyCpu extends Module {
  val io = IO(new Bundle {
    val result     = Output(UInt(32.W))
    val debug_pc   = Output(UInt(32.W))
    val debug_inst = Output(UInt(32.W))
  })

  // --- パイプラインレジスタの定義 ---
  // ステージ間の「関所」を作ります
  val if_id_reg  = RegInit(0.U.asTypeOf(new IF_ID_Bundle))
  val id_ex_reg  = RegInit(0.U.asTypeOf(new ID_EX_Bundle))
  val ex_mem_reg = RegInit(0.U.asTypeOf(new EX_MEM_Bundle))
  val mem_wb_reg = RegInit(0.U.asTypeOf(new MEM_WB_Bundle))

  // --- 部品のインスタンス化 ---
  val regfile = Module(new RegisterFile)
  val alu     = Module(new ALU)
  val imem    = Mem(1024, UInt(32.W))
  val dmem    = Mem(1024, UInt(32.W))//非同期メモリなので1クロック待たなくていい
  loadMemoryFromFile(imem, "src/main/resources/program.hex")

  // ==============================================================
  // 1. IF Stage (Instruction Fetch) - 命令を取ってくる
  // ==============================================================
  val pc = RegInit(0.U(32.W))
  val pc_next = Wire(UInt(32.W)) // 次のPC（今は単純に+4）
  
  // 分岐ロジックは後で実装するので、今はとりあえず進むだけ
  pc_next := pc + 4.U
  pc := pc_next

  val if_inst = imem(pc >> 2)

  // [IF -> ID] レジスタへ書き込み
  if_id_reg.pc   := pc
  if_id_reg.inst := if_inst


  // ==============================================================
  // 2. ID Stage (Instruction Decode) - 解読 & レジスタ読み出し
  // ==============================================================
  val id_inst = if_id_reg.inst
  val id_pc   = if_id_reg.pc

  // 命令の解読
  val rs1_addr = id_inst(19, 15)
  val rs2_addr = id_inst(24, 20)
  val rd_addr  = id_inst(11, 7)
  val opcode   = id_inst(6, 0)
  val funct3   = id_inst(14, 12)
  val funct7   = id_inst(31, 25)

  // 即値生成
  val imm_i = Cat(Fill(20, id_inst(31)), id_inst(31, 20)).asSInt
  val imm_s = Cat(Fill(20, id_inst(31)), id_inst(31, 25), id_inst(11, 7)).asSInt
  val imm_u = Cat(id_inst(31, 12), 0.U(12.W)).asSInt
  val imm_j = Cat(Fill(11, id_inst(31)), id_inst(31), id_inst(19, 12), id_inst(20), id_inst(30, 21), 0.U(1.W)).asSInt

  // 制御信号の生成（ALU制御やメモリアクセス制御）
  val is_load  = opcode === "b0000011".U
  val is_store = opcode === "b0100011".U
  val is_branch= opcode === "b1100011".U
  val is_jal   = opcode === "b1101111".U
  val is_jalr  = opcode === "b1100111".U
  val is_lui   = opcode === "b0110111".U
  val is_auipc = opcode === "b0010111".U
  val is_alu_i = opcode === "b0010011".U

  // レジスタファイルへの接続
  regfile.io.rs1_addr := rs1_addr
  regfile.io.rs2_addr := rs2_addr

  // [ID -> EX] レジスタへ書き込み
  id_ex_reg.pc       := id_pc
  id_ex_reg.rs1_data := regfile.io.rs1_data
  id_ex_reg.rs2_data := regfile.io.rs2_data
  id_ex_reg.rs1_addr := rs1_addr
  id_ex_reg.rs2_addr := rs2_addr

  
  // 即値の選択（ALUに渡す即値を1つに絞る）
  // StoreならS, LUI/AUIPCならU, JALならJ, それ以外はI とする簡易ロジック
  id_ex_reg.imm := Mux(is_store, imm_s.asUInt,
                   Mux(is_lui || is_auipc, imm_u.asUInt,
                   Mux(is_jal, imm_j.asUInt, imm_i.asUInt)))

  id_ex_reg.rd_addr  := rd_addr
  id_ex_reg.func3    := funct3
  id_ex_reg.func7    := funct7
  id_ex_reg.opcode   := opcode
  
  // 制御信号を次へ送る
  id_ex_reg.mem_wr     := is_store
  id_ex_reg.mem_rd     := is_load
  // 分岐やストア以外ならレジスタに書き込む
  id_ex_reg.reg_wr     := (rd_addr =/= 0.U) && !is_store && !is_branch
  id_ex_reg.mem_to_reg := is_load


  // ==============================================================
  // 3. EX Stage (Execute) - 計算 (フォワーディング付き)
  // ==============================================================
  
  // --- フォワーディング制御ロジック ---
  // 「1つ先の命令(MEMステージ)」が書き込もうとしているレジスタと、今使うレジスタが同じか？
  val forward_a_mem = ex_mem_reg.reg_wr && (ex_mem_reg.rd_addr =/= 0.U) && (ex_mem_reg.rd_addr === id_ex_reg.rs1_addr)
  val forward_b_mem = ex_mem_reg.reg_wr && (ex_mem_reg.rd_addr =/= 0.U) && (ex_mem_reg.rd_addr === id_ex_reg.rs2_addr)
  
  // 「2つ先の命令(WBステージ)」が書き込もうとしているレジスタと、今使うレジスタが同じか？
  val forward_a_wb  = mem_wb_reg.reg_wr && (mem_wb_reg.rd_addr =/= 0.U) && (mem_wb_reg.rd_addr === id_ex_reg.rs1_addr)
  val forward_b_wb  = mem_wb_reg.reg_wr && (mem_wb_reg.rd_addr =/= 0.U) && (mem_wb_reg.rd_addr === id_ex_reg.rs2_addr)

  // --- データの選択 (Muxの優先順位に注意！) ---
  // 優先順位: 
  // 1. 直前の命令 (MEMステージ) からのフォワーディング (一番新しいデータ)
  // 2. 2つ前の命令 (WBステージ) からのフォワーディング
  // 3. 通常のレジスタデータ (IDステージから来たやつ)

  val rs1_fwd = Mux(forward_a_mem, ex_mem_reg.alu_out,        // 1. MEMから横取り
                Mux(forward_a_wb,  mem_wb_reg.result_data,    // 2. WBから横取り
                id_ex_reg.rs1_data))                          // 3. 通常

  val rs2_fwd = Mux(forward_b_mem, ex_mem_reg.alu_out,
                Mux(forward_b_wb,  mem_wb_reg.result_data,
                id_ex_reg.rs2_data))

  // --- ALUへの入力 ---
  // src1: AUIPC, JAL のときは PC、それ以外は フォワーディングされたrs1
  val ex_is_auipc = id_ex_reg.opcode === "b0010111".U
  val ex_is_jal   = id_ex_reg.opcode === "b1101111".U
  
  alu.io.src1 := Mux(ex_is_auipc || ex_is_jal, id_ex_reg.pc, rs1_fwd)

  // src2: 即値を使う命令なら imm、R-Type/Branchなら フォワーディングされたrs2
  val ex_is_alu_r  = id_ex_reg.opcode === "b0110011".U
  val ex_is_branch = id_ex_reg.opcode === "b1100011".U
  
  alu.io.src2 := Mux(ex_is_alu_r || ex_is_branch, rs2_fwd, id_ex_reg.imm)

  alu.io.opcode := id_ex_reg.opcode
  alu.io.funct3 := id_ex_reg.func3
  alu.io.funct7 := id_ex_reg.func7

  // [EX -> MEM] レジスタへ書き込み
  ex_mem_reg.pc         := id_ex_reg.pc
  ex_mem_reg.alu_out    := alu.io.alu_out
  ex_mem_reg.rs2_data   := rs2_fwd // Store用データもフォワーディング済みの最新を使う！
  ex_mem_reg.rd_addr    := id_ex_reg.rd_addr
  ex_mem_reg.mem_wr     := id_ex_reg.mem_wr
  ex_mem_reg.mem_rd     := id_ex_reg.mem_rd
  ex_mem_reg.reg_wr     := id_ex_reg.reg_wr
  ex_mem_reg.mem_to_reg := id_ex_reg.mem_to_reg

  // ==============================================================
  // 4. MEM Stage (Memory Access) - メモリ読み書き
  // ==============================================================
  val mem_addr = ex_mem_reg.alu_out
  
  // 書き込み (Store)
  when(ex_mem_reg.mem_wr) {
    dmem(mem_addr >> 2) := ex_mem_reg.rs2_data
  }

  // 読み出し (Load)
  val mem_rdata = dmem(mem_addr >> 2)

  // [MEM -> WB] レジスタへ書き込み
  // Load命令ならメモリの値を、計算命令ならALUの値を渡す
  mem_wb_reg.result_data := Mux(ex_mem_reg.mem_to_reg, mem_rdata, ex_mem_reg.alu_out)
  mem_wb_reg.rd_addr     := ex_mem_reg.rd_addr
  mem_wb_reg.reg_wr      := ex_mem_reg.reg_wr


  // ==============================================================
  // 5. WB Stage (Write Back) - 最終書き込み
  // ==============================================================
  regfile.io.wr_en   := mem_wb_reg.reg_wr
  regfile.io.rd_addr := mem_wb_reg.rd_addr
  regfile.io.wr_data := mem_wb_reg.result_data

  // --- デバッグ出力 ---
  // WBステージの結果を見る
  io.result     := mem_wb_reg.result_data 
  // ※debug_pc は今実行が終わったWBステージのPCを出したいが、
  // MEM_WBレジスタにPCを含めていないので、とりあえずIFのPCを出しておく（不正確）
  io.debug_pc   := pc 
  io.debug_inst := if_inst
}