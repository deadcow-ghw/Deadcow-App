# Politique de sécurité — Deadcow-App

## Versions supportées

| Version | Statut |
|---------|--------|
| v1.30 (build 60) | ✅ Supportée — derniers correctifs de sécurité |
| < v1.30 | ❌ Non supportée |

## Bonnes pratiques de sécurité appliquées

- **Aucun secret committé** : le keystore de signature et ses mots de passe ne sont jamais versionnés. Ils doivent être fournis via `keystore.properties` (gitignoré) ou les variables d'environnement `DEADCOW_STORE_PASSWORD` / `DEADCOW_KEY_PASSWORD`.
- **Sauvegarde désactivée** : `android:allowBackup="false"` empêche l'extraction des données via ADB.
- **Trafic chiffré** : `android:usesCleartextTraffic="false"` — tout le trafic réseau utilise HTTPS.
- **Vérification de signature** : l'auto-mise à jour vérifie que l'APK téléchargé est signé avec le même certificat que l'application installée (fail-closed).
- **Permissions minimales** : seules les permissions nécessaires aux fonctions de pentest sont déclarées (IR, NFC, Bluetooth, Wi-Fi, caméra, microphone).

## Points d'attention (fonctionnalités pentest)

Deadcow est une boîte à outils d'audit de sécurité. Certaines fonctionnalités requièrent des permissions étendues :

- `REQUEST_INSTALL_PACKAGES` — nécessaire pour l'auto-installation des mises à jour APK.
- Accès root / Shizuku — utilisé uniquement pour l'installation silencieuse des mises à jour (optionnel, jamais forcé).
- `BLUETOOTH_ADVERTISE`, `CHANGE_WIFI_STATE`, `TRANSMIT_IR` — nécessaires aux fonctions de test radio/sans-fil.

Ces fonctionnalités sont intentionnelles et font partie du scope de pentest de l'application.

## Signaler une vulnérabilité

Si vous découvrez un problème de sécurité, ouvrez une issue sur le dépôt GitHub ou contactez le mainteneur. Ne publiez pas de détails publics avant qu'un correctif ne soit disponible.
