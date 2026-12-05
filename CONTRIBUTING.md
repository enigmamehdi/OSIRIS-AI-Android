# Contributing

Thanks for helping improve OSIRIS AI for Android.

## Development setup

- Android Studio
- JDK 17
- Android SDK Platform 36
- Gradle 8.13

Open the project root in Android Studio and let Gradle sync. Build with:

```bash
gradle :app:assembleDebug
```

## Pull requests

1. Keep the app native; do not replace the map with a WebView.
2. Keep network requests off the main thread.
3. Handle non-2xx responses and missing upstream feeds without fabricating data.
4. Include source attribution, cache/refresh behaviour, and license details for new map layers.
5. Update README when implementation status changes.
6. Run the Android debug build before submitting.

## Reporting security issues

Do not publish credentials, private camera URLs, or sensitive target information in public issues. Use GitHub's private vulnerability reporting when available.
