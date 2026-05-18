#!/bin/bash
set -e  # エラーが起きたらそこで即停止する設定

# 0. ツールがインストールされているか確認
if ! command -v riscv64-unknown-elf-gcc &> /dev/null; then
    echo "Error: riscv64-unknown-elf-gcc が見つかりません。"
    echo "brew install riscv-gnu-toolchain を実行しましたか？"
    exit 1
fi

echo "1. Compiling..."
# -O2 オプションを追加（最適化してコードサイズを小さくする）
riscv64-unknown-elf-gcc -march=rv32i -mabi=ilp32 -nostdlib -T link.ld -O2 -o program.elf start.S main.c

echo "2. Extracting Binary..."
riscv64-unknown-elf-objcopy -O binary program.elf program.bin

echo "3. Converting to Hex (Mac version)..."
# macOSでは od の代わりに hexdump を使うのが確実です
# 4バイトずつ読み込んで、8桁の16進数で改行区切りで出力する
hexdump -v -e '1/4 "%08x" "\n"' program.bin > program.hex

# 4. 確認
if [ -s program.hex ]; then
    echo "Success! program.hex created."
    # 中身の先頭3行を表示してみる
    echo "--- Head of program.hex ---"
    head -n 3 program.hex
    echo "---------------------------"
else
    echo "Error: program.hex is empty!"
    exit 1
fi