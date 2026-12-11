# CanarySMS

## Android 手机上的自建 SMS 网关

CanarySMS 将一台 Android 备用机变成可自托管的 HTTP 短信网关节点。应用内运行 Ktor CIO HTTP 服务，默认监听 `8080`，通过 Android SIM 发送短信，并在本地记录发送与请求日志。

::: tip 适合谁
需要验证码、系统告警、自动化脚本或私有服务发送短信，同时希望保留设备与数据控制权的开发者。
:::

## 能做什么

- **HTTP API**：通过 JSON 调用短信发送与网关状态接口。
- **Bearer Token**：支持在设置中生成和修改 API Token；发送接口也兼容请求体或查询参数中的 `token`。
- **本地日志**：使用 Room 保存短信记录和请求日志，可在应用中搜索、筛选失败记录并重发。
- **常驻服务**：使用 Android Foreground Service 保持网关运行，可选开机自启。
- **Tunnel 指引**：应用内提供 Cloudflare Tunnel 的快速隧道和 Token 隧道命令。
- **Material 3 界面**：支持动态配色以及浅色、深色和跟随系统模式。

## 从这里开始

<div class="vp-raw home-actions">
  <a class="action" href="/guide/quick-start">快速开始</a>
  <a class="action secondary" href="/guide/api">查看 HTTP API</a>
  <a class="action secondary" href="/guide/configuration">了解配置</a>
</div>

## 工作方式

```text
调用方 ── HTTP/JSON + Token ──> Android 上的 CanarySMS
                                      │
                                      ├─ Ktor CIO（默认 :8080）
                                      ├─ SIM / Android SMS
                                      └─ Room：消息与请求日志
```

## 文档范围

本文档根据仓库 README、Kotlin 源码、Android Manifest 和 Gradle 配置整理。项目当前提供 Android 应用源码；仓库没有声明已发布 APK 下载地址，因此安装章节以本地构建和安装为准。

[在 GitHub 查看源码](https://github.com/BOOMDEE/CanarySMS)
