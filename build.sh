#!/usr/bin/env bash
# Compile et fabrique dist/find-my-word.jar (aucune dépendance externe).
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"

JAVAC="${JAVAC:-javac}"
JAR_TOOL="${JAR_TOOL:-jar}"

echo "1) compilation"
rm -rf build
mkdir -p build/classes
"$JAVAC" -encoding UTF-8 -d build/classes $(find src -name "*.java")

echo "2) embarquement du dictionnaire dans le JAR"
cp mots_fr_5_lettres_equilibres_1000.json build/classes/

echo "3) fabrication du JAR exécutable"
mkdir -p dist
cat > build/MANIFEST.MF <<'EOF'
Manifest-Version: 1.0
Main-Class: jeu.Main
Implementation-Title: Find My Word
Implementation-Version: 1.0
EOF
"$JAR_TOOL" cfm dist/find-my-word.jar build/MANIFEST.MF -C build/classes .

echo "4) terminé : dist/find-my-word.jar"
echo "   lancer : java -jar dist/find-my-word.jar"
