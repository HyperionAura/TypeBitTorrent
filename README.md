# TypeBitTorrent

[简体中文](README.zh-CN.md) · [Releases](https://github.com/HyperionAura/TypeBitTorrent/releases)

TypeBitTorrent is a BitTorrent client for Windows, Linux, and Android, with an authenticated WebUI for NAS and headless Linux installations. The native client uses Compose Multiplatform and Material 3 Expressive. A Rust worker owns the TypeBit engine, and the desktop window and WebUI share the same application store.

![TypeBitTorrent desktop transfer view on Windows](assets/screenshots/desktop.png)

## Install and run

| Platform | First run |
| --- | --- |
| Windows | Run the installer, or extract the portable ZIP and launch `TypeBitTorrent.exe`. |
| Linux | Extract the archive for your architecture and run `TypeBitTorrent/bin/TypeBitTorrent`. A graphical session is required for the desktop window. |
| Android | Install the APK. Android 8.0 (API 26) or later is required. |
| NAS | Use the Docker image build, the Unraid template, the fnOS package, or the Linux launcher in headless mode. See the [NAS deployment guide](docs/nas.md). |

Choose **Add torrent** to import a `.torrent` file or paste a magnet link. The file tree becomes available when metadata has loaded. Set file priorities and the save directory before starting the download.

## Transfer workspace

- **Manage downloads.** Inspect transfer rates, verified pieces, trackers, peers, and file priorities. The desktop view includes status and category filters, a sortable table, and a grid view.
- **Seed existing files.** Run a local data check to verify existing pieces against the torrent metadata before seeding. The torrent creator supports files and directories, custom announce URLs, and a private flag.
- **Find and follow content.** Search configured torrent sources and browse RSS or Atom subscriptions. Search coverage depends on each source's availability. Feed entries open in the browser.
- **Tune the interface.** Light, dark, and AMOLED modes share Material color, typography, and shape tokens. Android offers a solid navigation bar by default, with optional Aero, Liquid, and Gaussian glass effects.

| Android | NAS WebUI |
| --- | --- |
| <a href="assets/screenshots/android.png"><img src="assets/screenshots/android.png" alt="TypeBitTorrent running on Android" width="245"></a> | <a href="assets/screenshots/webui.png"><img src="assets/screenshots/webui.png" alt="TypeBitTorrent WebUI running in Chromium" width="720"></a> |

The screenshots show two paused Ubuntu release torrents in running Windows, Android, and WebUI clients.

On Android phones, settings open in a grouped directory. [Settings directory](assets/screenshots/android-settings.png) · [Appearance](assets/screenshots/android-appearance.png)

## Headless mode

```bash
./TypeBitTorrent/bin/TypeBitTorrent --headless --bind=127.0.0.1 --port=18881 \
  --data="$HOME/.typebit" --downloads="$HOME/Downloads"
```

Open `http://127.0.0.1:18881`. The initial username is `admin`. Set `TYPEBIT_PASSWORD` through your service or container configuration, or use the initial password printed at startup for a new configuration. For remote access, point an HTTPS reverse proxy at the WebUI and follow the proxy and cookie settings in the [NAS guide](docs/nas.md).

## Build from source

Use JDK 17 and Rust 1.95 or later. The native bridge builds TypeBit 0.1.12 from `native/Cargo.lock`. Android builds require SDK 37.1, Build Tools 37.0.0, NDK `28.2.13676358`, and the four Rust Android targets used in CI. [Release procedure](docs/release.md)

```powershell
# Windows desktop
powershell -ExecutionPolicy Bypass -File scripts/build-desktop.ps1
.\gradlew.bat :composeApp:desktopTest :composeApp:createDistributable

# Android with the SDK, NDK, and Rust targets installed
powershell -ExecutionPolicy Bypass -File scripts/build-android.ps1
```

```bash
# Linux desktop and headless distribution
bash scripts/build-linux.sh
```

The Android script writes the debug APK under `composeApp/build/outputs/apk/debug/`. Desktop app images are written under `composeApp/build/compose/binaries/main/app/`.

## Project layout

| Path | Responsibility |
| --- | --- |
| `composeApp/src/commonMain` | Compose UI, settings, application state, and engine facade |
| `composeApp/src/androidMain` and `desktopMain` | Platform lifecycle, rendering and file integration, and the desktop WebUI server |
| `native/` | JNI bridge, engine worker, sockets, and disk integration |
| `scripts/` and `packaging/` | Build, package, and deployment tooling |

[Architecture](docs/architecture.md) · [Settings](docs/settings.md) · [NAS and WebUI](docs/nas.md) · [Release procedure](docs/release.md)

TypeBitTorrent is distributed under the PolyForm Perimeter License 1.0.0. See the [license](LICENSE) and [third-party notices](NOTICE.md).
