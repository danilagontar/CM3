#!/usr/bin/env bash
set -euo pipefail

root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
mvn -B -q -Dstyle.color=never -f "$root/pom.xml" -DskipTests package
exec java -jar "$root/target/uvm.jar" "$@"
