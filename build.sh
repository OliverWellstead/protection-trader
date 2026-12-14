#!/usr/bin/env bash
# Builds the plugin with javac and jar. Needs JDK 25 on the PATH or in JAVA_HOME.
set -euo pipefail
cd "$(dirname "$0")"

VERSION="1.1.0"
PAPER_VERSION="26.3.build.277-stable"
ADVENTURE_VERSION="5.2.0"
LIBS="libs"
OUT="build"
JAVA_BIN="${JAVA_HOME:+$JAVA_HOME/bin/}"

mkdir -p "$LIBS" "$OUT/classes" "$OUT/libs"

fetch() {
  if [ ! -f "$2" ]; then
    echo "Downloading $2"
    curl -fsSL -o "$2" "$1"
  fi
}

fetch "https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/${PAPER_VERSION}/paper-api-${PAPER_VERSION}.jar" \
  "$LIBS/paper-api-${PAPER_VERSION}.jar"
fetch "https://repo1.maven.org/maven2/net/kyori/adventure-api/${ADVENTURE_VERSION}/adventure-api-${ADVENTURE_VERSION}.jar" \
  "$LIBS/adventure-api-${ADVENTURE_VERSION}.jar"
fetch "https://repo1.maven.org/maven2/net/kyori/adventure-key/${ADVENTURE_VERSION}/adventure-key-${ADVENTURE_VERSION}.jar" \
  "$LIBS/adventure-key-${ADVENTURE_VERSION}.jar"
fetch "https://repo1.maven.org/maven2/net/kyori/examination-api/1.3.0/examination-api-1.3.0.jar" \
  "$LIBS/examination-api-1.3.0.jar"
fetch "https://repo1.maven.org/maven2/org/jetbrains/annotations/26.0.2/annotations-26.0.2.jar" \
  "$LIBS/annotations-26.0.2.jar"
fetch "https://repo1.maven.org/maven2/com/google/guava/guava/33.6.0-jre/guava-33.6.0-jre.jar" \
  "$LIBS/guava-33.6.0-jre.jar"

CP="$(ls "$LIBS"/*.jar | tr '\n' ':')"

rm -rf "$OUT/classes"
mkdir -p "$OUT/classes"

"${JAVA_BIN}javac" --release 25 -Xlint:all -encoding UTF-8 -cp "$CP" -d "$OUT/classes" \
  $(find src/main/java -name '*.java')

cp src/main/resources/plugin.yml src/main/resources/config.yml "$OUT/classes/"

"${JAVA_BIN}jar" --create --file "$OUT/libs/ProtectionTrader-${VERSION}.jar" -C "$OUT/classes" .

echo "Built $OUT/libs/ProtectionTrader-${VERSION}.jar"
