#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo 'Использование: bash demo.sh <1|2|3|4|5>' >&2
    exit 2
}

[[ $# == 1 ]] || usage

stage=$1
case "$stage" in
    1) revision=c8faeaee35c3963705b88cf73526f08567736838 ;;
    2) revision=d4fb745976398fcc0eccf51e65258c5075d288a4 ;;
    3) revision=1360b81d8466e279d3bd29cce7e3a5d933e2538f ;;
    4) revision=5587c4c98bab0a4e4548b37dafe521c0b2b474d1 ;;
    5) revision=HEAD ;;
    *) usage ;;
esac

repo_root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
demo_dir=$(mktemp -d)
trap 'rm -rf -- "$demo_dir"' EXIT
output_dir="$repo_root/target/demo/$stage"

git -C "$repo_root" log -1 --oneline "$revision"
git -C "$repo_root" archive "$revision" | tar -xf - -C "$demo_dir"
cd "$demo_dir"

show() {
    printf '\n$' >&2
    printf ' %q' "$@" >&2
    printf '\n' >&2
    "$@"
}

expect_error() {
    local expected=$1
    local status=0
    shift
    show "$@" || status=$?
    printf 'Код завершения: %s\n' "$status"
    if [[ "$status" != "$expected" ]]; then
        printf 'Ожидался код %s\n' "$expected" >&2
        return 1
    fi
}

show_dump() {
    local example=$1
    local start=$2
    local end=$3
    show cat "examples/$example.yaml"
    show ./run.sh asm "examples/$example.yaml" "target/$example.bin"
    show ./run.sh interp "target/$example.bin" "target/$example.xml" "$start" "$end"
    show cat "target/$example.xml"
}

show mvn -B -Dstyle.color=never "-Dtest=Stage${stage}Test" test

case "$stage" in
    1)
        show cat examples/spec.yaml
        show ./run.sh asm examples/spec.yaml target/spec.bin --test
        printf '%s\n' '- load: 2048' > invalid.yaml
        expect_error 2 ./run.sh asm invalid.yaml target/invalid.bin --test
        ;;
    2)
        show cat examples/spec.yaml
        show ./run.sh asm examples/spec.yaml target/spec.bin --test
        show od -An -tx1 target/spec.bin
        ;;
    3)
        show_dump copy 10 17
        expect_error 2 ./run.sh interp target/copy.bin target/invalid.xml 17 10
        ;;
    4)
        show_dump not 20 26
        ;;
    5)
        for example in vector vector-varied vector-limits vector-signed; do
            show_dump "$example" 32 47
        done
        ;;
esac

if [[ "$stage" != 1 ]]; then
    mkdir -p "$output_dir"
    for artifact in target/*.bin target/*.xml; do
        if [[ -f "$artifact" ]]; then
            cp -- "$artifact" "$output_dir/"
        fi
    done
    printf '\nФайлы демонстрации сохранены в %s\n' "$output_dir"
fi
