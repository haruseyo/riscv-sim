error id: file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/main/scala/mycpu/MyCpu.scala:`<none>`.
file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/main/scala/mycpu/MyCpu.scala
empty definition using pc, found symbol in pc: `<none>`.
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -chisel3/Output.
	 -chisel3/Output#
	 -chisel3/Output().
	 -chisel3/util/Output.
	 -chisel3/util/Output#
	 -chisel3/util/Output().
	 -Output.
	 -Output#
	 -Output().
	 -scala/Predef.Output.
	 -scala/Predef.Output#
	 -scala/Predef.Output().
offset: 212
uri: file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/main/scala/mycpu/MyCpu.scala
text:
```scala
package mycpu

import chisel3._
import chisel3.util._

class MyCpu extends Module {
  val io = IO(new Bundle {
    val imem_addr = Output(UInt(32.W))
    val imem_inst = Input(UInt(32.W))
    val result    = Outp@@ut(UInt(32.W))
  })

  // --- 定義エリア ---
  val pc = RegInit(0.U(32.W))
  val inst = io.imem_inst
  val rs1 = inst(19, 15)
  val rs2 = inst(24, 20)
  val rd  = inst(11, 7)
  val opcode = inst(6, 0)
  val funct3 = inst(14, 12)
  val funct7 = inst(31, 25)

  val registers = Reg(Vec(32, UInt(32.W)))
  val rs1_data = Mux(rs1 === 0.U, 0.U, registers(rs1))
  val rs2_data = Mux(rs2 === 0.U, 0.U, registers(rs2))
  val dmem = Mem(1024, UInt(32.W))

  val alu_out = Wire(UInt(32.W))
  val br_flg  = Wire(Bool()) // 分岐するかどうかのフラグ

  // --- 即値生成 ---
  val imm_i = Cat(Fill(20, inst(31)), inst(31, 20)).asSInt
  val imm_s = Cat(Fill(20, inst(31)), inst(31, 25), inst(11, 7)).asSInt
  
  // ★B-Type (Branch用) の即値生成（RISC-Vの仕様通りにビットを並べ替え）
  // 12bit目はinst(31), 10:5はinst(30:25), ... とバラバラに入っています
  val imm_b = Cat(Fill(19, inst(31)), inst(31), inst(7), inst(30, 25), inst(11, 8), 0.U(1.W)).asSInt

  // --- 1. Fetch & PC Update Logic (ここが変わりました！) ---
  val next_pc = Wire(UInt(32.W))
  
  // もし分岐フラグ(br_flg)が立ったら、PC + imm_b に飛ぶ。そうでなければ PC + 4
  when(br_flg) {
    next_pc := (pc.asSInt + imm_b).asUInt
  } .otherwise {
    next_pc := pc + 4.U
  }
  
  pc := next_pc
  io.imem_addr := pc

  // --- 2. Execute ---
  alu_out := 0.U
  br_flg  := false.B // デフォルトは分岐しない
  
  switch(opcode) {
    is("b0010011".U) { // I-Type (ADDI)
       when(funct3 === "b000".U) { alu_out := (rs1_data.asSInt + imm_i).asUInt }
    }
    is("b0110011".U) { // R-Type (ADD, SUB)
      when(funct3 === "b000".U) {
        when(funct7 === "b0100000".U) { alu_out := rs1_data - rs2_data }
        .otherwise                     { alu_out := rs1_data + rs2_data }
      }
    }
    is("b0000011".U) { // LW
       val addr = (rs1_data.asSInt + imm_i).asUInt
       alu_out := dmem(addr >> 2)
    }
    is("b0100011".U) { // SW
       val addr = (rs1_data.asSInt + imm_s).asUInt
       dmem(addr >> 2) := rs2_data
    }
    
    // ★BEQ (Branch if Equal) の追加
    is("b1100011".U) { 
      when(funct3 === "b000".U) { // BEQ
        // 値が等しければ分岐フラグを立てる
        when(rs1_data === rs2_data) {
          br_flg := true.B
        }
      }
    }
  }

  // --- 4. Writeback ---
  // Branch命令(1100011)も書き込みはしない
  val is_store = opcode === "b0100011".U
  val is_branch = opcode === "b1100011".U

  when(rd =/= 0.U && !is_store && !is_branch) {
    registers(rd) := alu_out
  }

  io.result := alu_out
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: `<none>`.