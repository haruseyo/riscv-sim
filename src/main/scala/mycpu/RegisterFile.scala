package mycpu

import chisel3._
import chisel3.util._

class RegisterFile extends Module {
  val io = IO(new Bundle {
    // 読み出し用ポート (Read)
    val rs1_addr = Input(UInt(5.W))
    val rs2_addr = Input(UInt(5.W))
    val rs1_data = Output(UInt(32.W))
    val rs2_data = Output(UInt(32.W))
    
    // 書き込み用ポート (Write)
    val rd_addr  = Input(UInt(5.W))
    val wr_data  = Input(UInt(32.W))
    val wr_en    = Input(Bool()) // 書き込み許可信号
  })

  // 32個のレジスタ
  val regs = Reg(Vec(32, UInt(32.W)))

  // 読み出し (0番レジスタは常に0)
  io.rs1_data := Mux(io.rs1_addr === 0.U, 0.U, regs(io.rs1_addr))
  io.rs2_data := Mux(io.rs2_addr === 0.U, 0.U, regs(io.rs2_addr))

  // 書き込み (0番以外 かつ 書き込み許可のとき)
  when(io.wr_en && io.rd_addr =/= 0.U) {
    regs(io.rd_addr) := io.wr_data
  }
}