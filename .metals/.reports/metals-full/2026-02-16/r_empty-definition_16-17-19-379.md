error id: file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/test/scala/mycpu/MyCpuTest.scala:
file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/test/scala/mycpu/MyCpuTest.scala
empty definition using pc, found symbol in pc: 
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -chisel3/c/io/debug_inst/peek.
	 -chisel3/c/io/debug_inst/peek#
	 -chisel3/c/io/debug_inst/peek().
	 -chiseltest/c/io/debug_inst/peek.
	 -chiseltest/c/io/debug_inst/peek#
	 -chiseltest/c/io/debug_inst/peek().
	 -c/io/debug_inst/peek.
	 -c/io/debug_inst/peek#
	 -c/io/debug_inst/peek().
	 -scala/Predef.c.io.debug_inst.peek.
	 -scala/Predef.c.io.debug_inst.peek#
	 -scala/Predef.c.io.debug_inst.peek().
offset: 572
uri: file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/test/scala/mycpu/MyCpuTest.scala
text:
```scala
package mycpu

import chisel3._
import chiseltest._
import org.scalatest.flatspec.AnyFlatSpec

class MyCpuTest extends AnyFlatSpec with ChiselScalatestTester {
  behavior of "MyCpu"

  it should "run C program" in {
    test(new MyCpu) { c =>
      // C言語は命令数が多いので、長めに回す (200クロックくらい)
      // 途中で結果が出たら break してもいいですが、今回はログを垂れ流します
      var found = false
      
      println("--- Simulation Start ---")
      
      for (i <- 0 until 50) {
        val pc   = c.io.debug_pc.peek().litValue
        val res  = c.io.result.peek().litValue
        val inst = c.io.debug_inst.@@peek().litValue
        
        // ログを見やすく整形して表示
        // Result(書き込みデータ)が 0 以外のときだけ目立つようにする
        if (res != 0) {
           println(f"Clock $i%3d : PC=0x$pc%04x | Inst=0x$inst%08x | Result = $res (0x$res%x) ★Change!")
        } else {
           // 何も書き込んでいないときはシンプルに
           // println(f"Clock $i%3d : PC=0x$pc%04x | Inst=0x$inst%08x | -")
        }

        // 答え合わせ: 10 + 20 = 30 (0x1e)
        // C言語の return c; が実行されると、レジスタに 30 が書き込まれる瞬間があるはず
        if (res == 30) {
          println(f"!!! FOUND IT !!! Result 30 detected at Clock $i")
          found = true
        }

        c.clock.step(1)
      }
      
      println("--- Simulation End ---")
      
      // 最後に、一度でも30が出たかチェック
      if (found) {
        println("Test Passed: C program calculated 10 + 20 = 30 successfully!")
      } else {
        fail("Test Failed: Result 30 was never found.")
      }
    }
  }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: 