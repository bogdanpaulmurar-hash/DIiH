# DIiH — aplicația Android

WebView pe pagina live (`Config.APP_URL`) + notificări programate, verificare în fundal, 11 widgeturi.
Pagina se actualizează singură; un APK nou e nevoie doar când se schimbă codul din acest folder.

## Build
1. Android SDK (platforms;android-35, build-tools;35.0.0), JDK 17, Gradle 8.11+; `local.properties` cu `sdk.dir=...`.
2. Mărește `apkVersionCode` și `apkVersionName` în `app/build.gradle.kts`.
3. Semnare (cheia NU e în repo; e în fișierele private ale proiectului):
   `DIIH_KEYSTORE_PATH=... DIIH_KEYSTORE_PASSWORD=... DIIH_KEY_ALIAS=diih DIIH_KEY_PASSWORD=... gradle assembleRelease`
4. Copiază APK-ul în `apk/DIiH-X.Y.Z.apk` și actualizează `apk/latest.json` (aplicația îl citește și oferă instalarea peste).

SHA-1 certificat: F8:73:AE:3C:96:20:05:2E:4F:7B:1D:90:17:11:29:62:B5:BC:88:3C (pentru clientul OAuth Android).
