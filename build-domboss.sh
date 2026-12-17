#!/usr/bin/env bash
# Builds this fork as a plain jar for domboss-server, without Gradle.
# usage: build-domboss.sh <classpath (Minestom + gson + javax.json + mql)> <out.jar>
# Compiled classes go next to out.jar (<dir>/wsee-classes); keep it outside the source tree.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
JAVA_ROOT="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
CP="$1"
JAR="${2:?usage: build-domboss.sh <classpath> <out.jar>}"
OUT="$(dirname "$JAR")/wsee-classes"
rm -rf "$OUT"; mkdir -p "$OUT/META-INF"
find "$ROOT/src/main/java" -name '*.java' > "$OUT.sources"
if ! "$JAVA_ROOT/bin/javac" -encoding UTF-8 --release 21 -nowarn -cp "$CP" -d "$OUT" @"$OUT.sources" > "$OUT.log" 2>&1; then
    grep -v '^Note:' "$OUT.log" >&2; echo "wsee-domboss: compile failed" >&2; exit 1
fi
cp "$ROOT/LICENSE" "$OUT/META-INF/LICENSE.wsee"
cp "$ROOT/NOTICE" "$OUT/META-INF/NOTICE.wsee"
rm -f "$JAR"
"$JAVA_ROOT/bin/jar" --create --file "$JAR" -C "$OUT" .
echo "Built $JAR"
