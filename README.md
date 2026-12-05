# OSIRIS AI for Android

Native, open-source Android companion for the OSIRIS AI live intelligence map.

> **Status: early development (0.1.0).** This repository is a native Kotlin/Jetpack Compose foundation, not a feature-complete port of the website yet.

## Project goals

- Build a native Android experience; no WebView wrapper.
- Preserve the original OSIRIS layer preset and source URL.
- Render map data with MapLibre Native.
- Integrate documented public OSIRIS feeds and clearly mark integrations that still need source contracts.
- Provide a dark intelligence-style interface, launcher icon, and splash screen.

## Original layer preset

The app retains this exact URL and query:

`https://osirisai.live/?layers=transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles`

## Current implementation

- Kotlin + Jetpack Compose Android app shell.
- MapLibre Native map using a CARTO Dark Matter style.
- Native layer controls for all 14 requested layers.
- API client for the documented `/api/transit`, `/api/cctv`, `/api/earthquakes`, `/api/fires`, and `/api/weather` endpoints.
- Feed request status and manual refresh.
- Custom launcher/splash artwork.

### Known limitations

The current milestone is a scaffold. It fetches and summarizes selected JSON feeds but does not yet render all returned records as map features. The published API reference does not currently document a public read contract for every requested visual layer. `cables`, `sdk_air`, `sdk_naval`, `live_clouds`, `wind`, `rain`, `wind_controls`, `rain_controls`, and `wind_particles` therefore remain marked as pending rather than displaying fabricated data. CCTV stream playback, native weather rasters/particles, location permission, background tracking, and offline caching are also not implemented yet.

Before implementing those layers, their source URLs, schemas, attribution requirements, refresh intervals, and terms must be verified against OSIRIS's actual web implementation and service documentation.

## Build locally

Requirements:

- Android Studio with Android SDK Platform 36
- JDK 17
- Gradle 8.13 or compatible Gradle installation

Open the repository in Android Studio, allow Gradle sync, then run the `app` configuration on an Android 8.0+ device/emulator.

Build a debug APK from a terminal with:

```bash
gradle :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Continuous integration

GitHub Actions runs the Android debug build on pushes and pull requests to `main`, and uploads the APK as a workflow artifact.

## Open source license

This project is distributed under the Apache License 2.0. See [LICENSE](LICENSE).

## Contributing

Bug reports and feature requests are welcome through GitHub Issues. Please include Android version, device model, steps to reproduce, and relevant logs. Do not publish API keys, credentials, or private camera URLs in issues.

## Attribution and third-party services

OSIRIS AI is an independent community Android client and is not represented as an official OSIRIS product. OSIRIS AI website/API availability and terms remain controlled by their respective operators. The base map style and tiles are provided by CARTO; review their current terms and attribution requirements before production distribution.
