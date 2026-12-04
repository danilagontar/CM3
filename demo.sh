#!/usr/bin/env bash
set -euo pipefail

root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
if [[ $# != 1 || ! $1 =~ ^[1-4]$ ]]; then
    echo "Использование: ./demo.sh <1|2|3|4>" >&2
    exit 2
fi
printf '\nЭтап %s\n\n' "$1"
exec mvn -B -Dstyle.color=never -f "$root/pom.xml" "-Dtest=Stage${1}Test" test
