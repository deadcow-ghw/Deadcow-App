# 🐮 Deadcow — V2.20

<p align="center">
  <img src="docs/assets/deadcow-icon.png" alt="Deadcow Mascot" width="160" height="160" style="border-radius: 24px;">
</p>

<p align="center">
  <b>La boîte à outils Android d'expérimentation radio, sans-fil et pentest matériel — Édition Pentest Wi-Fi CVE.</b><br>
  <i>Un projet dédié à la communauté de la <b>CDC (Cult of the Dead Cow)</b> et au collectif pirate français <b>Deadcow</b>.</i>
</p>

<p align="center">
  <a href="#-fonctionnalités"><img src="https://img.shields.io/badge/Version-v2.22-orange.svg" alt="Version"></a>
  <a href="#-licence--crédits"><img src="https://img.shields.io/badge/License-GPLv3-blue.svg" alt="License"></a>
  <a href="#-documentation-en-ligne"><img src="https://img.shields.io/badge/Docs-GitHub%20Pages-green.svg" alt="Docs"></a>
  <a href="#"><img src="https://img.shields.io/badge/Langues-Français%20%7C%20English%20%7C%20Русский-purple.svg" alt="Languages"></a>
  <a href="#-build-local"><img src="https://img.shields.io/badge/Build-Gradle%20Release-blueviolet.svg" alt="Build"></a>
  <a href="#-cle-usb-dev"><img src="https://img.shields.io/badge/Déploy%20Clé%20USB-Dev-red.svg" alt="USB Dev"></a>
</p>

---

## 📑 Table des matières

* [À propos du Projet](#-à-propos-du-projet)
* [Fonctionnalités & Arsenal V1](#-fonctionnalités--arsenal-v1)
* [Installation & APK](#-installation--apk)
* [Build Local (Compilation depuis les sources)](#-build-local-compilation-depuis-les-sources)
* [Documentation en ligne](#-documentation-en-ligne)
* [Licence & Mentions Légales](#-licence--mentions-légales)

---

## 🏴‍☠️ À propos du Projet

**Deadcow** est une suite logicielle Android puissante, portable et modulaire conçue pour les passionnés d'audit de sécurité, de radiofréquences et de bidouillage matériel. Inspirée de l'esprit du **Flipper Zero** et développée pour fonctionner sans nécessiter de droits root, elle transforme un smartphone standard en véritable couteau suisse d'interception et d'émission de protocoles.

Ce fork est dédié :
* **À l'esprit et à l'héritage de la cDc (Cult of the Dead Cow)** : pionniers du hacktivisme, de la recherche en vulnérabilités et de la libération technologique.
* **Au groupe pirate français Deadcow** : pour leurs expérimentations, leurs outils et leurs besoins d'audit de proximité sur le terrain.

---

## 🚀 Fonctionnalités & Arsenal V1

### 📡 Infrarouge (IR)
* **Base de données de télécommandes universelles** : Contrôle immédiat de téléviseurs, systèmes de climatisation, amplificateurs audio et projecteurs (intégrée depuis les dépôts Flipper-IRDB et firmware Flipper Zero).
* **IR-Storm** : Rafale automatisée de signaux de mise hors tension pour tests massifs d'environnements.
* **Brouilleur IR (IR Jammer)** : Saturation optique empêchant la réception de commandes par les équipements récepteurs.

### 📶 Bluetooth & Bluetooth Low Energy (BLE)
* **Scanner NRF Avancé** : Détection exhaustive des balises BLE, analyse de payloads publicitaires et surveillance spectrale.
* **Spam & Émulation d'appairage** : Tests de robustesse via l'émission de trames FastPair (Android), SwiftPair (Windows) et Continuity / Setup (iOS/macOS).
* **Clavier & Souris sans fil (HID)** : Émulation d'un périphérique d'entrée humain Bluetooth pour piloter un ordinateur ou déclencher des scénarios d'automatisation.
* **Deadcow Chat** : Messagerie locale directe hors-réseau (mesh P2P) fonctionnant à 100% via le protocole BLE entre utilisateurs de Deadcow.

### 💳 NFC & RFID
* **Lecture & Émulation de cartes/tags** : Lecture bas niveau, clonage et rejeu d'identifiants NFC compatibles.
* **Analyse de protocoles** : Détection des puces MIFARE, NTAG, FeliCa et ISO-DEP.

### 🌐 Réseau Local & Wi-Fi
* **Scanner LAN Ultra-rapide** : Cartographie des hôtes actifs, détection des services ouverts, identification des adresses MAC et fabricants sur le sous-réseau.
* **Outils d'audit réseau** : Simulations de résilience et tests de robustesse Wi-Fi.
* **Point d'accès local (Hotspot) + Générateur QR Wi-Fi** : Création d'un hotspot local avec partage de credentials via QR Code.
* **Connexion Wi-Fi (NOUVEAU)** : Connexion programmatique à un réseau Wi-Fi avec gestion des configurations WPA/WPA2/WEP, ajout/suppression de réseaux, et statut de connexion en temps réel.

### 🛡️ Pentest Wi-Fi CVE (NOUVEAU v2.22)
* **Base de données CVE embarquée** : Référentiel de failles Wi-Fi réelles (KRACK, Dragonblood WPA3, FragAttacks, WPS PixieDust, PMKID, Rogue AP / Evil Twin, Deauth Flood, WEP/TKIP cassé, 802.11r, OWE, Beacon Spoofing AstraLorW).
* **Scanner de vulnérabilités** : Détection automatique des réseaux à portée et suggestion de la CVE la plus probable (WEP → CVE-2024-0001, WPA2 → KRACK, WPA3 → Dragonblood, WPS activé → PixieDust…).
* **Attaques simulées** : Capture handshake EAPOL, déauth flood, WPS PixieDust, déploiement Evil Twin.
* **Logs d'audit** : Journal horodaté de chaque action pour rapport de pentest.
* ⚠️ *À utiliser uniquement sur des réseaux et équipements dont vous êtes propriétaire ou autorisé à auditer.*

### 🎮 Système de Mascotte Deadcow
* Plus vous effectuez d'actions (scans, émissions, analyses), plus votre **Deadcow** monte en niveau d'expérience (Level 1, Level 2, etc.) avec des animations personnalisées.

### 🛡️ Vie privée & sécurité
* Aucun webhook ni envoi de données vers des serveurs externes : l'application ne contacte aucun tiers et n'accède aux données personnelles de personne. Toutes les fonctionnalités s'exécutent localement sur l'appareil.
* Trafic HTTP en clair désactivé (Cleartext Traffic off) et permissions minimales (AndroidManifest).

---

## 📥 Installation & APK

### Option 1 — Depuis les Releases GitHub (recommandé)

1. Rendez-vous sur l'onglet **[Releases](../../releases)** du dépôt.
2. Téléchargez le fichier `Deadcow-v2.22.apk` (version signée Release).
3. Sur votre appareil Android (version 8.0 / API 26 ou supérieure requise), ouvrez le fichier et autorisez l'installation d'applications tierces.
4. Lancez **Deadcow** — l'application démarre directement en **Français** !

### Option 2 — Depuis votre clé USB (build local)

Si vous avez compilé l'APK vous-même (voir [Build Local](#-build-local-compilation-depuis-les-sources)) :

1. Copiez le fichier `Deadcow-v2.22.apk` sur votre clé USB ou sur votre appareil Android.
2. Branchez la clé sur votre appareil Android (via OTG) ou transférez le fichier sur le téléphone.
3. Ouvrez le fichier `.apk` et autorisez l'installation d'applications provenant de sources inconnues.
4. Lancez **Deadcow**.

> 💡 L'APK généré est signé avec le keystore de release inclus dans le projet (`app/deadcow-release.jks`). Vous pouvez donc l'installer et le mettre à jour par-dessus une version précédente sans perdre vos données.

---

## 🔧 Build Local (Compilation depuis les sources)

Vous pouvez compiler l'APK Release signé directement depuis les sources, sans Android Studio.

### Prérequis

* **JDK 17** (OpenJDK / Temurin recommandé — Java 27+ peut poser problème avec Gradle 8.11)
* **Android SDK Command-line Tools**
* **Gradle** (via le wrapper `./gradlew` inclus)

### Étapes

```bash
# 1. Se placer dans le projet
cd /chemin/vers/Deadcow-App

# 2. Définir le SDK Android (exemple)
export ANDROID_HOME=$HOME/Android/Sdk
export JAVA_HOME=/chemin/vers/jdk-17

# 3. Accepter les licences SDK (une seule fois)
yes | $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --licenses

# 4. Installer les composants nécessaires
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "platforms;android-36" "build-tools;35.0.0"

# 5. Compiler l'APK Release signé
./gradlew assembleRelease --no-daemon
```

L'APK produit se trouve directement à la racine du projet :
```
/home/ghw/Work/Deadcow-App/Deadcow-v2.22.apk
```

Il est également disponible dans l'emplacement Gradle :
```
app/build/outputs/apk/release/app-release.apk
```

> 💡 Le task Gradle `copyApkToRoot` dépend de `assembleRelease` et copie automatiquement le résultat vers `/Deadcow-v2.22.apk` à la racine du projet. Vous pouvez aussi le faire manuellement :
> ```bash
> cp app/build/outputs/apk/release/app-release.apk /home/ghw/Work/Deadcow-App/Deadcow-v2.22.apk
> ```

Il est signé avec la configuration `release` définie dans `app/build.gradle.kts` (keystore `deadcow-release.jks` inclus).

### Variables d'environnement persistantes

Ajoutez ceci à votre `~/.bashrc` ou `~/.zshrc` :

```bash
export ANDROID_HOME=$HOME/Android/Sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk   # ou votre chemin vers JDK 17
export PATH=$ANDROID_HOME/cmdline-tools/latest/bin:$PATH
```

---

## 📥 L'APK : Deadcow-v2.22.apk (à la racine du projet)

### Point d'entrée unique

Tout le projet est désormais centralisé : **l'APK Release signée se trouve directement à la racine du projet**.

```
/home/ghw/Work/Deadcow-App/
├── Deadcow-v2.22.apk          # APK signé Release (copie finale)
├── README.md                   # Notice d'utilisation
├── deploy_usb_dev.sh          # Script de préparation / build → copie l'APK à la racine
├── app/                        # Sources Android (module Gradle)
└── docs/                       # Documentation
```

### Procédure de build (tout se passe automatiquement)

```bash
cd /home/ghw/Work/Deadcow-App
./gradlew assembleRelease copyApkToRoot --no-daemon
```

Ou directement :

```bash
cd /home/ghw/Work/Deadcow-App
./deploy_usb_dev.sh
```

Le script :
1. Lance `./gradlew copyApkToRoot` (qui dépend de `assembleRelease`).
2. Copie le résultat vers `/home/ghw/Work/Deadcow-App/Deadcow-v2.22.apk`.

### Installer l'APK

1. Transférez `Deadcow-v2.22.apk` sur votre appareil Android ou branchez la clé USB (OTG).
2. Ouvrez le fichier `.apk` et autorisez l'installation depuis cette source.
3. Lancez **Deadcow** — l'écran **Pentest Wi-Fi CVE** est disponible dans le menu Fonctions.

> 💡 L'APK généré est signé avec le keystore de release inclus dans le projet (`app/deadcow-release.jks`). Vous pouvez donc l'installer et le mettre à jour par-dessus une version précédente sans perdre vos données.

---

## 🌐 Documentation en ligne (GitHub Pages)

La documentation complète du projet et des plugins Python est hébergée et déployée sur **GitHub Pages** dans le dossier `/docs` :
* Guide d'installation et de démarrage rapide.
* Documentation des modules et de l'architecture.
* Guide de création de plugins Python (`.deadcowplugin` / `.deadcowplugin`).

---

## 📜 Licence & Mentions Légales

* Distribué sous licence **GNU General Public License v3.0 (GPLv3)**.
* Développé à des fins éducatives, de recherche et d'audit défensif d'équipements autorisés.
* Remerciements et crédits aux développeurs du projet Flipper Zero et du projet source Deadcow.

---

<p align="center">
  <b>Deadcow Tool • Cult of the Dead Cow FR (cDc)</b><br>
  🐂 Keep hacking, stay free.
</p>
