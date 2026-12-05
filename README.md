# OSIRIS AI for Android

An open-source native Android companion project for the OSIRIS AI live intelligence map.

> **Status: early development (0.1.0).** This is an initial Kotlin/Jetpack Compose foundation, not a feature-complete port of the website. It currently provides a native feed dashboard and API request/status layer. Full map rendering is a planned milestone.

## Goals

- Native Android interface (no WebView wrapper).
- Preserve the exact requested OSIRIS layer preset.
- Integrate documented public OSIRIS data endpoints.
- Add native map rendering and visual layer adapters as source contracts are verified.
- Keep unsupported layers visibly pending rather than inventing data.

## Original layer preset

`https://osirisai.live/?layers=transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles`

## Implemented in this milestone

- Kotlin + Jetpack Compose native Android app shell.
- Dark OSIRIS-style feed dashboard.
- Selection controls for all 14 requested layers.
- API client for the documented `/api/transit`, `/api/cctv`, `/api/earthquakes`, `/api/fires`, and `/api/weather` endpoints.
- Request status and manual refresh.
- Vector launcher and splash artwork.
- GitHub Actions workflow for building a debug APK.

## Not implemented yet

- MapLibre map view and actual map feature rendering (MapLibre dependency is included, integration remains pending).
- Conversion of API response schemas into map symbols, clusters, heatmaps, or overlays.
- CCTV stream playback.
- Native cloud, wind, rain, and particle raster/tile layers.
- Public read contracts for `cables`, `sdk_air`, `sdk_naval`, `live_clouds`, `wind`, `rain`, `wind_controls`, `rain_controls`, and `wind_particles`.
- Location permission, background tracking, and offline caching.

The published API reference currently documents only a subset of the feeds. Before implementing remaining layers, their actual source URLs, schemas, attribution requirements, refresh intervals, and terms must be verified against OSIRIS's web implementation and service documentation.

## Build locally

Requirements:

- Android Studio with Android SDK Platform 36
- JDK 17
- Gradle 8.13 (or compatible)

Open the repository in Android Studio and allow Gradle sync. To build a debug APK from a terminal with Gradle installed:

```bash
gradle :app:assembleDebug
```

The APK output path is `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions also builds the debug APK on pushes and pull requests to `main`, then uploads it as a workflow artifact.

## License

Apache License 2.0. See [LICENSE](LICENSE).

## Contributing

Issues and pull requests are welcome. Include Android version, device model, reproduction steps, and relevant logs. Do not publish API keys, credentials, or private camera URLs.

## Attribution

This is an independent community Android client and is not represented as an official OSIRIS product. OSIRIS website/API availability and terms are controlled by their respective operators. MapLibre and any future basemap/tile providers retain their own licenses and attribution requirements.
