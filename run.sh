#!/usr/bin/env bash
set -euo pipefail

project_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$project_dir"
mkdir -p target/classes
find src/main/java -name '*.java' -print > target/main-sources.txt
javac --release 17 -encoding UTF-8 -Xlint:all -d target/classes @target/main-sources.txt

if [[ "${1:-}" == "--check" ]]; then
    mkdir -p target/test-classes
    find src/test/java -name '*.java' -print > target/test-sources.txt
    javac --release 17 -encoding UTF-8 -Xlint:all -cp target/classes \
        -d target/test-classes @target/test-sources.txt
    java -Xss16m -Djava.awt.headless=true -cp target/classes:target/test-classes sorting.SortChecks
else
    # Last-pivot Quick Sort intentionally keeps its two recursive calls.
    # The larger stack permits the 4,000-item worst-case experiment.
    java -Xss16m -cp target/classes sorting.Main "$@"
fi
