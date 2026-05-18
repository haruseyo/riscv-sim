/* link.ld */
OUTPUT_ARCH( "riscv" )
ENTRY( _start )

SECTIONS
{
  . = 0x00000000; /* アドレス0から開始 */
  .text : { *(.text) }
  .data : { *(.data) }
  .bss  : { *(.bss) }
}