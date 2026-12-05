# OSIRIS AI for Android

[نسخه فارسی](README.fa.md)

Open-source native Android client for the OSIRIS Intelligence live map.

> **Milestone 0.3.0 — active development.** The app now has a native MapLibre map, selectable map layers, live API clients, and an automated debug-APK build. It is not yet a full one-to-one port of every web feature.

## Features in this milestone

- Native Kotlin + Jetpack Compose interface (no WebView).
- MapLibre Native map with a dark CARTO basemap.
- Map overlay toggles for the original 14-layer preset.
- Live data adapters:
  - SDK Air / SDK Naval — public SSE event stream (shows only entities actually published to the OSIRIS SDK store)
  - Earthquakes — OSIRIS API / USGS
  - Wildfires — OSIRIS API / NASA FIRMS
  - Severe weather events — OSIRIS API / NASA EONET, NOAA/NWS and GDACS
  - Public CCTV camera locations — OSIRIS API
  - Live transit vehicles — OSIRIS API, requested for the visible map bounding box
  - Undersea cable routes — OSIRIS public GeoJSON data
  - Wind field — OSIRIS API / NOAA GFS, sampled into map points
  - Rain radar — OSIRIS API / RainViewer, newest raster frame
  - Live cloud cover — NOAA/NESDIS WMS raster overlay
- Initial feed loading, manual refresh, response/error states, and 20-second transit refresh throttling.
- Custom vector launcher icon and dark splash screen.
- GitHub Actions debug APK build and artifact upload.
- Dependabot, bug/feature issue templates, contribution guidance, and third-party attribution notice.

## Original layer preset

The exact initial website URL and query are retained:

`https://osirisai.live/?layers=transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles`

## Layer implementation status

| Layer | Current state |
|---|---|
| transit | Live vehicle points from the visible map bounding box |
| cctv_previews | Public camera locations; camera playback not yet implemented |
| earthquakes | Live event points |
| fires | Live hotspot points |
| weather | Live severe-weather event points |
| cables | GeoJSON line overlay |
| sdk_air / sdk_naval | Public SDK SSE stream connected; only displays entities when external publishers have ingested them |
| live_clouds | NOAA satellite WMS raster overlay |
| wind | NOAA GFS field sampled into map points; animated streamlines not yet implemented |
| rain | Latest RainViewer raster frame |
| wind_controls / rain_controls | Timeline/control panels not yet implemented |
| wind_particles | Animated particle renderer not yet implemented; currently shares sampled wind points |

The public OSIRIS API documents the data contracts used by the implemented feeds. Unsupported SDK streams and visual controls are not represented as working features. API/provider outages are shown as errors rather than fabricated values.

## Build locally

Requirements:

- Android Studio
- JDK 17
- Android SDK Platform 36 and Build Tools 36.0.0
- Gradle 8.13

Open the repository root in Android Studio and allow Gradle sync. Or run:

```bash
gradle :app:assembleDebug
```

The debug APK is written to:

`app/build/outputs/apk/debug/app-debug.apk`

Every push or pull request to `main` triggers the Android CI workflow. Successful builds upload an artifact named `osiris-ai-debug-apk` under the repository's Actions page.

## Data, privacy and attribution

This app makes direct HTTPS requests to the OSIRIS public API and the map/tile providers listed in [NOTICE](NOTICE). The API can return public camera metadata; this milestone only plots camera locations and does not play or record camera streams. No API credentials are bundled in the app.

Review the terms, rate limits, privacy requirements and attribution conditions of each provider before distributing a production release.

## License

Apache License 2.0. See [LICENSE](LICENSE).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md). Please include device/Android details and reproduction steps in bug reports. Never publish API keys, private camera URLs, or other credentials in issues.
