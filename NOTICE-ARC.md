# NOTICE — fork ARC de PhoneBox

Ce dépôt (`nvuqk/arc-phonebox`) est un fork de [ersinkoc/phonebox](https://github.com/ersinkoc/phonebox), sous licence
MIT. La licence d'origine (`LICENSE`, copyright Ersin KOÇ) est conservée telle quelle et s'applique au code amont comme
aux modifications de ce fork.

Le fork part du commit amont `bf43d46d0a12` et suit l'audit de sécurité ARC du 28/11/2026 (verdict GO_AVEC_CORRECTIFS).
Les modifications sont sur la branche `arc/durcissement-0`, un commit par point. Elles portent sur l'application
Android ; le côté agent (Windows/.NET) n'est pas modifié ici.

Aucun build n'a été lancé pour cette passe : le code amont est traité comme non fiable et le build se fera dans le
conteneur hermétique décrit par l'audit (§3).

## Modifications

### H1 — appairage
- `AndroidManifest.xml` : suppression des deux `<intent-filter>` d'appairage (`https://ersinkoc.github.io/phonebox/pair`
  et `phonebox://pair`).
- `MainActivity` : un intent entrant ne déclenche plus d'appairage (l'activité reste exportée comme lanceur, donc un
  intent explicite aurait pu porter une URI d'appairage). L'appairage se fait par USB/adb uniquement.
- `AgentLink.PairLink.isLocalAddress` : refuse les adresses IPv4 du téléphone lui-même (échec fermé).
- Dialogue d'appairage (gardé, mais plus appelé) : empreinte affichée en entier, `filterTouchesWhenObscured`, bouton de
  confirmation actif après 3 s.

### H2 — chaîne de build
- `gradle-wrapper.properties` : `distributionSha256Sum` de Gradle 8.11.1, vérifiée le 28/11/2026 sur
  services.gradle.org et gradle.org/release-checksums.

### H3 — CI amont
- `release.yml`, `build.yml`, `pages.yml` et `sign-test.yml` déplacés vers `.github/workflows-disabled/` : GitHub Actions
  ne les exécute plus.

### H4 — signature
- `app/build.gradle.kts` : plus de `signingConfigs` ni de repli sur la clé debug ; la release sort non signée.

### H5 — sauvegarde Android
- `android:allowBackup="false"`, `fullBackupContent="@xml/backup_rules"` et
  `dataExtractionRules="@xml/data_extraction_rules"`, qui excluent tous les domaines, y compris dans `<device-transfer>`.

### M5 — trafic en clair
- `network_security_config.xml` : `cleartextTrafficPermitted="false"` partout.
- `WebViewAssetLoader.setHttpAllowed(false)`, `PANEL_ORIGIN` en `https://`, `MIXED_CONTENT_NEVER_ALLOW`.
- La migration amont du localStorage https vers http n'est plus lancée.

### M8 — notifications
- L'écoute des notifications démarre sans aucune app listée (l'amont ajoutait l'app Téléphone et l'app SMS par défaut, codes 2FA compris).

### M10 / M11 — SDK
- `minSdk = 28` (amont : 21).
- `buildToolsVersion = "35.0.0"`.

### §4 — retiré ou désactivé
- Widget web et widget HTML personnalisé (`W.html`) et tableau Home Assistant par adresse (`W.hadash`) : remplacés par
  un bloc « removed in the ARC fork » ; `webFrame` ne crée plus de cadre.
- Widgets Internet : météo et prévisions (`W.weather`, `W.forecast`, `loadWeather` sans requête), qualité de l'air
  (`W.air`), Hacker News, devises et crypto (`W.hackernews`, `W.exchange`, `W.crypto`).
- `safeFetch` n'atteint plus que l'API de l'agent, sans repli vers `/agent/api/proxy?url=`.
- READ_CONTACTS retirée avec `ContactNames.kt` et la demande dans `BridgeActivity`.
- RECORD_AUDIO retirée, dictée désactivée (`DICTATION_ENABLED = false` ; réactivable avec la permission et la requête
  `RecognitionService`).
- Extra `agentWake` ignoré : l'app ne lève plus jamais le verrouillage.
- `WebView.setWebContentsDebuggingEnabled(false)` dans tous les types de build.

## Reste à faire (seconde passe)
- M1 (sandbox imposé aux routes d'images, refus de l'hôte `appassets` dans les URL), M4 (CSP du panneau, en-tête de garde
  avec la clé), M6 (jeton et clé USB chiffrés par Android Keystore), M7 (échec d'épinglage distinct de « hors ligne »).
- M8 : masquer les notifications `VISIBILITY_SECRET` ou sensibles.
- M11 : `android.builder.sdkDownload=false` (nom à confirmer) et écosystème `gradle` dans dependabot.
- H2 : `verification-metadata.xml` au premier build hermétique.
- Points bas de l'audit, côté agent (proxy, `agentWake`, page d'appairage), et `window.Android` réduit aux méthodes utiles.
