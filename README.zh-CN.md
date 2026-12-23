# TypeBitTorrent

[English](README.md) · [发行版本](https://github.com/HyperionAura/TypeBitTorrent/releases)

TypeBitTorrent 是一款面向 Windows、Linux 和 Android 的 BitTorrent 客户端，也可以在 NAS 或无图形环境的 Linux 主机上通过 WebUI 管理。原生界面使用 Compose Multiplatform 和 Material 3 Expressive。TypeBit 引擎由独立的 Rust 线程驱动，桌面端与 WebUI 共用应用状态和操作入口。

![TypeBitTorrent 在 Windows 上的传输任务界面](assets/screenshots/desktop.png)

## 安装与启动

| 平台 | 启动方式 |
| --- | --- |
| Windows | 运行安装程序，或解压便携版 ZIP 后启动 `TypeBitTorrent.exe`。 |
| Linux | 解压对应架构的发行包，运行 `TypeBitTorrent/bin/TypeBitTorrent`。打开桌面窗口需要图形会话。 |
| Android | 安装 APK，系统版本需为 Android 8.0（API 26）或更高。 |
| NAS | 可以使用 Docker 构建、Unraid 模板、飞牛 fnOS 安装包或 Linux 无界面模式。参见 [NAS 部署指南](docs/nas.md)。 |

在「添加种子」中导入 `.torrent` 文件或粘贴磁力链接。元数据就绪后，可以在文件树里选定下载范围和优先级，确认保存目录后再开始传输。

## 传输与任务管理

- **查看任务。** 查看实时速率、已校验分块、Tracker、Peer 和文件优先级。桌面端支持按状态和分类筛选，也可在可排序表格与网格之间切换。
- **制作种子与补种。** 可以从文件或目录制作种子，设置 Tracker、分块大小和私有标记。对已有数据执行本地校验后，可以用通过校验的分块做种。
- **搜索与订阅。** 支持多来源种子搜索与 RSS / Atom 订阅。搜索结果取决于来源是否可访问，订阅条目在浏览器中打开。
- **调整外观。** 浅色、深色和 AMOLED 共用 Material 色彩、排版与形状规范。Android 默认使用纯色导航，可在外观设置中切换 AeroGlass、LiquidGlass 和高斯模糊。

| Android | NAS WebUI |
| --- | --- |
| <a href="assets/screenshots/android.png"><img src="assets/screenshots/android.png" alt="TypeBitTorrent 在 Android 上的运行截图" width="245"></a> | <a href="assets/screenshots/webui.png"><img src="assets/screenshots/webui.png" alt="TypeBitTorrent WebUI 在 Chromium 中的运行截图" width="720"></a> |

截图来自实际运行的 Windows、Android 与 WebUI 客户端，画面中的两个 Ubuntu 发行镜像任务处于暂停状态。

Android 手机的设置按类别分组。[设置目录](assets/screenshots/android-settings.png) · [外观](assets/screenshots/android-appearance.png)

## 无界面模式

```bash
./TypeBitTorrent/bin/TypeBitTorrent --headless --bind=127.0.0.1 --port=18881 \
  --data="$HOME/.typebit" --downloads="$HOME/Downloads"
```

在浏览器中打开 `http://127.0.0.1:18881`。初始用户名为 `admin`。可通过服务或容器配置注入 `TYPEBIT_PASSWORD`，也可使用新配置首次启动时在终端显示的初始密码。通过远程网络访问时，可按 [NAS 部署指南](docs/nas.md) 配置 HTTPS 反向代理与会话 Cookie。

## 从源码构建

使用 JDK 17 和 Rust 1.95 或更新版本。原生桥接按 `native/Cargo.lock` 构建 TypeBit 0.1.12。Android 构建需要 SDK 37.1、Build Tools 37.0.0、NDK `28.2.13676358`，以及 CI 使用的四个 Rust Android targets。[发布流程](docs/release.md)

```powershell
# Windows 桌面端
powershell -ExecutionPolicy Bypass -File scripts/build-desktop.ps1
.\gradlew.bat :composeApp:desktopTest :composeApp:createDistributable

# 安装 SDK、NDK 和 Rust targets 后构建 Android
powershell -ExecutionPolicy Bypass -File scripts/build-android.ps1
```

```bash
# Linux 桌面与无界面发行包
bash scripts/build-linux.sh
```

Android 调试 APK 位于 `composeApp/build/outputs/apk/debug/`。桌面应用目录位于 `composeApp/build/compose/binaries/main/app/`。

## 代码结构

| 路径 | 职责 |
| --- | --- |
| `composeApp/src/commonMain` | Compose 界面、设置、应用状态与引擎门面 |
| `composeApp/src/androidMain` 与 `desktopMain` | 平台生命周期、渲染与文件接口、桌面 WebUI 服务 |
| `native/` | JNI 桥接、引擎工作线程、网络与磁盘接入 |
| `scripts/` 与 `packaging/` | 构建、打包与部署工具 |

[架构设计](docs/architecture.md) · [设置参考](docs/settings.md) · [NAS 与 WebUI](docs/nas.md) · [发布流程](docs/release.md)

TypeBitTorrent 使用 PolyForm Perimeter License 1.0.0。参见 [许可证](LICENSE) 与 [第三方声明](NOTICE.md)。
