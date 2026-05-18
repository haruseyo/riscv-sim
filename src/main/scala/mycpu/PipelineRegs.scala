package mycpu

import chisel3._
import chisel3.util._

// IFステージ -> IDステージ へ渡すデータ
class IF_ID_Bundle extends Bundle {
  val pc   = UInt(32.W)
  val inst = UInt(32.W)
}

// IDステージ -> EXステージ へ渡すデータ
class ID_EX_Bundle extends Bundle {
  val pc         = UInt(32.W)
  val rs1_data   = UInt(32.W)
  val rs2_data   = UInt(32.W)
  val imm        = UInt(32.W)
  val rd_addr    = UInt(5.W)
  val func3      = UInt(3.W)
  val func7      = UInt(7.W)
  val opcode     = UInt(7.W)
  
  // ★★★ ここを追加！ ★★★
  val rs1_addr   = UInt(5.W)
  val rs2_addr   = UInt(5.W)
  // ★★★★★★★★★★★★★

  val alu_op     = UInt(4.W) // (もし定義していなければ削除可)
  val mem_wr     = Bool()
  val mem_rd     = Bool()
  val reg_wr     = Bool()
  val mem_to_reg = Bool()
}

// EXステージ -> MEMステージ へ渡すデータ
class EX_MEM_Bundle extends Bundle {
  val pc         = UInt(32.W)
  val alu_out    = UInt(32.W)
  val rs2_data   = UInt(32.W)
  val rd_addr    = UInt(5.W)
  
  val mem_wr     = Bool()
  val mem_rd     = Bool()
  val reg_wr     = Bool()
  val mem_to_reg = Bool()
}

// MEMステージ -> WBステージ へ渡すデータ
class MEM_WB_Bundle extends Bundle {
  val result_data = UInt(32.W)
  val rd_addr     = UInt(5.W)
  val reg_wr      = Bool()
}