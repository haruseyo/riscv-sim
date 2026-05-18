package mycpu

import chisel3._
import chisel3.util._

class ALU extends Module {
  val io = IO(new Bundle {
    // 入力：どんな計算をするか？
    val opcode = Input(UInt(7.W))
    val funct3 = Input(UInt(3.W))
    val funct7 = Input(UInt(7.W))
    
    // 入力：計算するデータ2つ
    val src1   = Input(UInt(32.W))
    val src2   = Input(UInt(32.W))
    
    // 出力：計算結果と分岐フラグ
    val alu_out = Output(UInt(32.W))
    val br_flg  = Output(Bool())
  })

  // デフォルト値
  io.alu_out := 0.U
  io.br_flg  := false.B

  // MyCpuにあった計算ロジックをここに移植
  switch(io.opcode) {
    is("b0110111".U) { io.alu_out := io.src1 } // LUI (src1に即値を入れて渡す想定)
    is("b0010111".U) { io.alu_out := io.src1 + io.src2 } // AUIPC (PC + Imm)
    
    // I-Type & R-Type
    is("b0010011".U, "b0110011".U) { 
      switch(io.funct3) {
        is("b000".U) { // ADD, SUB
           // SUBになる条件: R-Type(0110011) かつ funct7が0100000
           val is_sub = io.opcode === "b0110011".U && io.funct7 === "b0100000".U
           io.alu_out := Mux(is_sub, io.src1 - io.src2, io.src1 + io.src2)
        }
        is("b001".U) { io.alu_out := io.src1 << io.src2(4, 0) } // SLL
        is("b010".U) { io.alu_out := Mux(io.src1.asSInt < io.src2.asSInt, 1.U, 0.U) } // SLT
        is("b011".U) { io.alu_out := Mux(io.src1 < io.src2, 1.U, 0.U) } // SLTU
        is("b100".U) { io.alu_out := io.src1 ^ io.src2 } // XOR
        is("b101".U) { // SRL, SRA
           val is_sra = io.funct7 === "b0100000".U
           io.alu_out := Mux(is_sra, (io.src1.asSInt >> io.src2(4, 0)).asUInt, io.src1 >> io.src2(4, 0))
        }
        is("b110".U) { io.alu_out := io.src1 | io.src2 } // OR
        is("b111".U) { io.alu_out := io.src1 & io.src2 } // AND
      }
    }
    
    // Load / Store (アドレス計算)
    is("b0000011".U) { io.alu_out := io.src1 + io.src2 } // LW (rs1 + imm)
    is("b0100011".U) { io.alu_out := io.src1 + io.src2 } // SW (rs1 + imm)
    
    // Branch (比較)
    is("b1100011".U) {
      switch(io.funct3) {
         is("b000".U) { when(io.src1 === io.src2) { io.br_flg := true.B } } // BEQ
      }
    }
  }
}