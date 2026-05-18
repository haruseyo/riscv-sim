// start.S
.section .text
.global _start

_start:
    // スタックポインタ(sp)をメモリの後ろの方(1024番地)に設定
    // ※あなたのCPUのdmemは1024ワードあるので、バイト換算で4096までいけますが
    //   とりあえず安全圏の1024あたりにしておきます。
    li sp, 1024

    // main関数へジャンプ
    call main

    // mainから戻ってきたら無限ループで止める
loop:
    j loop