# Settings reference

On phones, Settings opens a grouped directory. Select a category to open its page. Back returns to the directory and restores its scroll position. Wider windows show the categories and the selected page side by side.

Settings marked **live** take effect while the app runs. **Stored** settings are saved in the application configuration. Settings marked **restart** take effect at the next engine start.

## 行为 (Behavior)

| Option | Status |
| --- | --- |
| 语言 | **live** for localized labels in settings and confirmation dialogs |
| 退出/删除/移除标签确认 | live (dialogs) |
| 启动最小化 / 最小化到托盘 / 关闭到托盘 | stored (tray is roadmap on desktop) |
| 通知开关 | stored |
| 刷新间隔 | **live** (poll cadence) |

## 外观 (Appearance)

| Option | Status |
| --- | --- |
| 主题模式（跟随系统 / 亮色 / 暗色 / AMOLED） | **live** (drives the MD3 scheme; AMOLED = pure-black dark surfaces) |
| 启用壁纸 + 选择/清除壁纸 | **live** (wallpaper fills the window behind a blurred + DIM'd scrim; Android copies the pick to app-private storage) |
| 模糊半径 / 遮罩强度 | **live** after slider release. The theme adjusts the scrim using wallpaper brightness. |
| 配色方案 | **live**. Android 12+ can use the system dynamic palette. Monet uses the selected seed or wallpaper. Expressive 2021 and 2025 use the corresponding Material Color Utilities specification via MaterialKolor. Platforms without a system palette use the seed. |
| 导航玻璃 / 模糊半径 | **live** on the compact layout. Solid is the default. AeroGlass adds a tonal gradient over blur, LiquidGlass uses Haze refraction where supported, and Gaussian applies background blur. A radius of 0 dp uses the solid surface. |
| 壁纸预览 | **live**. Uses the same prepared image, scrim and scaling mode as the app backdrop. |

## 下载 (Downloads)

| Option | Status |
| --- | --- |
| 默认保存目录 | **live** (passed to every add) |
| 临时目录 | stored (engine writes directly to the save dir) |
| 预分配磁盘 | **live for new torrents** (Off/Sparse/Full, engine `Preallocation`) |
| 以暂停状态添加 | **live** |
| 最大活动下载/上传/种子数 | stored (no engine-side admission control) |
| 自动种子管理 (TMM) + 分类路径 | stored (categories are app-level; path mapping is not applied) |
| 分享率/时间限制、停止条件 | stored (engine has no seeding-limit hook) |

## 连接 (Connection)

| Option | Status |
| --- | --- |
| 监听端口 / 随机端口 | **live at engine start** (rebinding requires restart) |
| 最大连接数 / 每种子连接数 / 上传槽位 | partially live — `max_peers`/pipeline feed the engine; global conn/slot caps are host-side |
| 协议 TCP/UDP | stored (bridge always opens both) |
| 网络接口 | stored |
| 代理 | **live — SOCKS5 only** (outbound-only; SOCKS4/HTTP values decode but never enable) |
| IP 过滤器 | stored |
| 匿名模式 | read-only in Compose. The engine has no anonymous-mode setting. |
| 向所有 Tracker/层级通告 | **live** (engine walks BEP-12 tiers in order) |
| Peer TOS | stored |

## 域名解析 (Name resolution)

| Option | Status |
| --- | --- |
| 使用内置解析器 | **live at engine start** — on: the built-in recursive resolver (iterative from the root, QNAME minimisation, 0x20, DNSSEC where a chain exists) handles DHT bootstrap, UDP trackers and the URL guard; off: no upstream group is configured, so the resolver iterates from the root and asks no third party |
| 上游解析器 | **live at engine start** — one `scheme://ip[/path][#tls-name]` per line (`https://`, `tls://`, `udp://`/`tcp://`, or a bare IP for UDP). Well-known provider hostnames are mapped to their addresses; an entry that cannot be parsed is logged with its own text and skipped. Encrypted entries are only enabled when the platform trust store loaded |
| 启用 IPv6 | **live at engine start** — AAAA queries plus a dual-stack UDP socket for DHT and UDP trackers |
| 允许局域网 Web 种子 | **live at engine start** — off refuses RFC 1918/ULA targets; loopback and the cloud metadata address are refused regardless |

The resolver is the only place the client deliberately talks to a third party it
was not told about by a torrent, and it is therefore the only network feature
with its own off switch — and with the switch off it still resolves everything,
just by walking from the root itself. Counters (`dns_*`, including the mode,
per-upstream health and DNSSEC tallies) are exposed in 统计 and in the WebUI
`/api/stats`, so "are the upstreams reachable from here?" is an observation, not
a guess.

## 速度 (Speed)

| Option | Status |
| --- | --- |
| 全局下载/上传限制 | **live** — engine token buckets; upload follows the tolerance ceiling spec (100 KiB→10%, 200 KiB→9%, 1 MiB→1%), any 1 s window ≤ limit×(1+tol) |
| 备用限制 + 时间表 | **live** — the store re-applies limits when the window opens/closes |
| 慢速种子检测 | stored |

## BitTorrent

| Option | Status |
| --- | --- |
| DHT | **live at engine start** |
| PEX | read-only in Compose. The engine manages peer exchange. |
| LSD | **live at engine start** (BEP-14 multicast; Android holds a MulticastLock while active) |
| UPnP / NAT-PMP | **live at engine start** (dual-protocol mapping) |
| 加密模式 | read-only in Compose. The engine uses the plaintext peer protocol. |
| 每种子最大 Peers | **live for new torrents** |
| 请求流水线 / 请求超时 / 最大连续超时 / Endgame | **live for new torrents** |
| 智能分块调度 + 调度器权重 | **live for new torrents** (视频=顺序下载，边下边播) |
| 使用默认 Tracker + 额外 Tracker | **live for new torrents** (BEP-12 层级) |
| 磁盘缓存 / 磁盘分配 | **live at engine start** / **live for new torrents** |
| 做种/下载槽位、乐观间隔、快照超时 | **live for new torrents** |
| 屏蔽吸血客户端 | **live** (hard block on known leech clients) |
| 内容布局 | stored |

## WebUI

| option | effect |
|--------|--------|
| 启用 WebUI | **live** — the desktop build starts/stops the embedded server |
| 端口 | **live** — the socket is rebound when it changes |
| 用户名 / 密码 | **live** — read per request; PBKDF2 hash only, plaintext never stored |
| 允许局域网访问（桌面版） | **live** — off = `127.0.0.1`, on = `0.0.0.0` |
| 本机免登录 | **live** — loopback callers skip authentication |
| 主机头校验 | **live** — validates `Host` (DNS-rebinding defence) |
| 反向代理模式 | **live** — trust `X-Forwarded-For` / `X-Forwarded-Proto` |
| 启用 HTTPS | advisory only — this server speaks plain HTTP; terminate TLS in front |
| CSRF 保护 / 反点击劫持 | **live** — `X-TypeBit` header + `SameSite=Strict`, `X-Frame-Options`, CSP |
| 会话超时 / 最大登录失败 / 封禁时长 | **live** — session TTL and per-address throttling |

Headless deployments (`--headless`) bind `0.0.0.0` by default and can override
every one of these on the command line; see [nas.md](./nas.md).

## 高级 (Advanced)
The BitTorrent and Advanced pages edit the same `bitTorrent.cacheBytes` value. TypeBit 0.1.12 applies it at engine start to the disk write cache and to a separate shared budget for pieces under assembly or verification. The engine can process one piece larger than the budget to keep a transfer moving. Statistics report disk buffering, piece assembly and verification separately. `saveResumeDataIntervalSec` controls the live resume-save cadence. Other advanced network values are stored.

## RSS

The reader refreshes saved subscriptions on entry and displays up to 30 articles per feed. Unavailable feeds stay in the list so they can be retried or removed. RSS and Atom use streaming XML parsing with an 8 MiB response limit. `smartEpisodeFilter` and the auto-download reporter are stored.

## How to read this

"live for new torrents" means the value is pushed to the engine's
`SessionConfig` and applies to torrents added afterwards. Tracker URLs and
per-file priorities are runtime-settable (add/remove
without restart, selective download), so the detail tabs apply them live.
