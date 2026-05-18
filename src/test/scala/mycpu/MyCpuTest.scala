package mycpu

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec

class MyCpuTest extends AnyFlatSpec with ChiselScalatestTester {
  behavior of "MyCpu"

  // データハザードのテスト
  it should "detect hazard" in {
    test(new MyCpu) { c =>
      // パイプラインが埋まるまで少し時間がかかるので、長めに回す
      for (i <- 0 until 20) {
        val pc  = c.io.debug_pc.peek().litValue
        val res = c.io.result.peek().litValue
        
        // 0以外の結果が出たら報告する
        if (res != 0) {
           println(f"Clock $i : Result = $res")
           
           // ここでバグチェック！
           // 最初の命令 ADDI x1, 10 は「10」を出すはず
           // 次の命令 ADDI x2, x1, 10 は「20」を出すはず
           
           // もし「10」が2回続いて出てきたら、それはハザード（バグ）です！
           if (res == 10 && i > 5) {
             println("--> Detected 10! (Is this the first instruction or the hazard?)")
           }
        }
        c.clock.step(1)
      }
    }
  }
}