# DekApp - progetto Android

Contenuto del repository:
- www/index.html          l'app (HTML)
- native/                 plugin Android per leggere le cartelle
- .github/workflows/android.yml   costruisce l'APK e lo pubblica in Releases
- package.json, capacitor.config.json

Dopo il caricamento, Actions costruisce l'APK. Si scarica da Releases (apk).
Al primo avvio: Carica -> abilitare "Consenti gestione di tutti i file" per DekApp.
