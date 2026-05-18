error id: file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/test/scala/mycpu/MyCpuTest.scala:`<none>`.
file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/test/scala/mycpu/MyCpuTest.scala
empty definition using pc, found symbol in pc: `<none>`.
empty definition using semanticdb
empty definition using fallback
non-local guesses:
	 -chisel3/org/scalatest/flatspec.
	 -chiseltest/org/scalatest/flatspec.
	 -org/scalatest/flatspec.
	 -scala/Predef.org.scalatest.flatspec.
offset: 75
uri: file://<HOME>/Library/Mobile%20Documents/com~apple~CloudDocs/%E7%A0%94%E7%A9%B6/riscv-cpu/my_cpu/src/test/scala/mycpu/MyCpuTest.scala
text:
```scala
package mycpu

import chisel3._
import chiseltest._
import org.scalatest.fl@@atspec.AnyFlatSpec

class MyCpuTest extends AnyFlatSpec with ChiselScalatestTester {
  behavior of "MyCpu"

  it should "perform subtraction (10 - 3 = 7)" in {
    test(new MyCpu) { c =>
      // 手順1: x1 = 10 (ADDI x1, x0, 10)
      // 機械語: 0x00A00093
      c.io.imem_inst.poke("h00A00093".U)
      c.clock.step(1)

      // 手順2: x2 = 3 (ADDI x2, x0, 3)
      // 機械語: 0x00300113
      c.io.imem_inst.poke("h00300113".U)
      c.clock.step(1)

      // 手順3: x3 = x1 - x2 (SUB x3, x1, x2)
      // 機械語: 0x402081B3 (funct7=0100000, opcode=0110011)
      c.io.imem_inst.poke("h402081B3".U)
      
      // 実行前の確認
      println(f"Instruction: SUB x3, x1, x2")
      
      c.clock.step(1)

      // 結果確認: 10 - 3 = 7 になっているか？
      val result = c.io.result.peek().litValue
      println(f"Result: $result")
      
      c.io.result.expect(7.U)
    }
  }
}
```


#### Short summary: 

empty definition using pc, found symbol in pc: `<none>`.