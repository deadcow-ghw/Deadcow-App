#!/bin/bash
# ==============================================================================
# Deadcow v2.20 — Sortie APK à la racine du projet
# (Plus de build sur clé USB : l'APK est copiée directement dans le dossier du projet)
# ==============================================================================
set -euo pipefail

PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
APK_NAME="Deadcow-v2.20.apk"

echo "🐮 Deadcow v2.20 — Préparation de l'APK"
echo "============================================="

cd "$PROJECT_DIR"

# Vérifier que l'APK existe déjà (construite par Gradle via copyApkToRoot)
if [ -f "$PROJECT_DIR/$APK_NAME" ]; then
  echo "✅ APK déjà présente à la racine : $PROJECT_DIR/$APK_NAME"
  ls -lh "$PROJECT_DIR/$APK_NAME"
  echo ""
  echo "📱 Installez ce fichier sur votre appareil Android."
  exit 0
fi

# Sinon, lancer le build Gradle (qui copiera l'APK à la racine via copyApkToRoot)
echo "📦 Compilation de l'APK Release..."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
export JAVA_HOME="${JAVA_HOME:-/home/ghw/java/jdk17}"
./gradlew copyApkToRoot --no-daemon

if [ -f "$PROJECT_DIR/$APK_NAME" ]; then
  echo ""
  echo "✅ Build réussi ! APK à la racine : $PROJECT_DIR/$APK_NAME"
  ls -lh "$PROJECT_DIR/$APK_NAME"
  echo ""
  echo "📱 Transférez ce fichier sur votre appareil Android et installez-le."
else
  echo "❌ L'APK n'a pas été trouvée après le build."
  exit 1
fi
