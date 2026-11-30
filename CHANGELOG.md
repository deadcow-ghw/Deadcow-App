# Changelog Deadcow-App

## [v1.30 - build 60] — 2026-11-30

### 🔒 Sécurité
- Retrait du keystore `deadcow-release.jks` du suivi Git (clé de signature plus jamais committée)
- Mots de passe de signature retirés du code source : lus depuis `keystore.properties` (gitignoré) ou variables d'environnement `DEADCOW_STORE_PASSWORD` / `DEADCOW_KEY_PASSWORD`
- `android:allowBackup="false"` — empêche l'extraction des données d'app via `adb backup`
- `android:usesCleartextTraffic="false"` — tout le trafic en HTTPS, blocage du HTTP en clair
- Vérification de signature APK dans l'auto-mise à jour (fail-closed : si la signature ne correspond pas, l'installation est bloquée)

### 🏗️ Build & CI
- Gradle wrapper rétabli en 8.11.1 (checksum valide)
- APK Debug compilé avec succès sur Linux (JDK 17, Android SDK 36)
- Workflow GitHub Actions mis à jour (URL du dépôt `deadcow-ghw/Deadcow-App`)

### 📦 Auto-update
- `docs/version.json` publié (v1.30, build 60) pour le module `AutoUpdater`
- Vérification HTTPS obligatoire sur toutes les URLs de téléchargement et de redirection

---

## [v1.29 - build 57] — versions précédentes

- Corrections GATT (race conditions, détection Xiaomi)
- Restauration des paramètres Deadcow, leaderboard, sauvegarde, journal des modifications
- Nettoyage des crédits Dolphy
- Workflow CI : nettoyage automatique des runs (garde les 5 plus récents)

---

> ⚠️ **Note légale** : Deadcow est un outil d'audit défensif et d'expérimentation. À utiliser uniquement sur des équipements et réseaux que vous possédez ou dont vous avez l'autorisation explicite.
