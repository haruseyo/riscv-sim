import chisel3._
import chisel3.util._

class Core extends Module {
  val io = IO(new Bundle {
    val out = Output(UInt(32.W)) // 動作確認用の出力
  })

  // 1. Fetch ステージ
  val pc = RegInit(0.U(32.W)) // プログラムカウンタ（初期値0）
  pc := pc + 4.U              // 毎クロック 4バイト(32bit)進む

  // ここに命令メモリ(IMEM)がつながるイメージ
  // val instr = imem(pc) 

  io.out := pc // とりあえずPCを出力してみる
}