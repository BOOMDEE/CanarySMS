# CanarySMS Gateway Node 🐦📱

[**中文**](#中文文档) | [**English**](#english-documentation)

---

<a name="中文文档"></a>
## 🇨🇳 中文文档

[![Android](https://img.shields.io/badge/Platform-Android%208.0%2B-green.svg?style=flat-square&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.0-purple.svg?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Material Design 3](https://img.shields.io/badge/Design-Material%203-7B1FA2.svg?style=flat-square&logo=materialdesign)](https://m3.material.io)
[![Ktor](https://img.shields.io/badge/Server-Ktor%20CIO-000000.svg?style=flat-square&logo=ktor)](https://ktor.io)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg?style=flat-square)](LICENSE)

**CanarySMS** 是一款高可用、轻量级且完全私有化的 **Android 自建 SMS 短信网关节点**。它可以将您的旧 Android 手机或备用机转化为高效、安全的 HTTP SMS 发送网关，适用于验证码发送、系统告警通知、自动化脚本与私有化服务对接。

### ✨ 核心特性

- 🚀 **RESTful HTTP API**: 提供标准的 JSON 接口，支持发送短信、查询 SIM 卡状态及服务健康检查。
- 🔒 **Bearer Token 身份验证**: 动态生成与配置密钥，保障 API 安全调用。
- 🌐 **Cloudflare Tunnel 无缝穿透**: 内置 Cloudflare Tunnel 配置指南与快捷指令，无需公网 IP 即可安全暴露至外网。
- 📊 **实时 Dashboard**: 动态显示 HTTP 服务状态、SIM 运营商信息、手机 IP 物理地址以及每日发送配额。
- 📜 **Room 持久化日志**: 完整记录所有短信发送历史，支持搜索、筛选 (`SENT`/`FAILED`)、一键重发及客户端 IP 追踪。
- ⚡ **前台持久服务**: 采用 Android Foreground Service 保障服务常驻后台，支持开机自启 (`RECEIVE_BOOT_COMPLETED`) 与忽略电池优化。
- 🎨 **Material 3 Expressive UI**: 支持 Material You 动态配色与深色/浅色模式切换。

---

### 📡 API 接口文档

默认监听端口为 `8080`，所有请求需带上 Authorization 请求头：
```http
Authorization: Bearer <YOUR_API_TOKEN>
Content-Type: application/json
```

#### 1. 发送短信 (POST `/api/v1/send`)
**请求体**:
```json
{
  "phone": "+8613800138000",
  "message": "【CanarySMS】您的验证码是 888888"
}
```
**成功响应 (200 OK)**:
```json
{
  "success": true,
  "messageId": "csms_9f83a21b",
  "status": "SENT",
  "error": null
}
```

#### 2. 健康检查 (GET `/api/v1/health`)
**响应**:
```json
{
  "status": "OK",
  "uptimeMs": 3600000,
  "version": "1.0.0"
}
```

#### 3. SIM 卡状态 (GET `/api/v1/sim-status`)
**响应**:
```json
{
  "carrier": "China Mobile",
  "state": "READY",
  "simSlot": 0,
  "hasPermission": true
}
```

---

### 🌐 Cloudflare Tunnel 穿透配置

1. 在服务器或 PC 上安装 `cloudflared` 工具。
2. 运行一键转发指令（需处于同一局域网）：
   ```bash
   cloudflared tunnel --url http://<ANDROID_IP>:8080
   ```
3. 获得终端返回的免费 HTTPS 域名（如 `https://xxx.trycloudflare.com`）即可远程调用。

---

### 📄 开源协议

本项目采用 [Apache License 2.0](LICENSE) 协议开源。  
Copyright © 2026 尹嘉骐 (Yinjiaqi). All Rights Reserved.

---

<a name="english-documentation"></a>
## 🇬🇧 English Documentation

[![Android](https://img.shields.io/badge/Platform-Android%208.0%2B-green.svg?style=flat-square&logo=android)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.0-purple.svg?style=flat-square&logo=kotlin)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Ktor](https://img.shields.io/badge/Server-Ktor%20CIO-000000.svg?style=flat-square&logo=ktor)](https://ktor.io)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg?style=flat-square)](LICENSE)

**CanarySMS** is a high-availability, lightweight, and fully self-hosted **Android SMS Gateway Node**. It transforms any spare Android device into a secure HTTP SMS gateway for OTP verification, system alerts, automated scripts, and private microservice integrations.

### ✨ Key Features

- 🚀 **RESTful HTTP API**: Clean JSON endpoints for sending SMS, checking SIM status, and server health.
- 🔒 **Bearer Token Authentication**: Dynamic token generation to keep your HTTP API secure.
- 🌐 **Cloudflare Tunnel Integration**: Easily expose your local node over secure HTTPS without public IP or port forwarding.
- 📊 **Real-time Dashboard**: Live status of the HTTP server, SIM carrier, IP address, and daily SMS limit.
- 📜 **Room Local Persistence**: Historical logging with search, status filtering (`SENT`/`FAILED`), one-tap resend, and client IP auditing.
- ⚡ **Foreground Background Service**: Uses Android Foreground Service to avoid background killing, supporting boot autostart (`RECEIVE_BOOT_COMPLETED`) and battery optimization exemption.
- 🎨 **Material 3 Expressive UI**: Built with Jetpack Compose, dynamic color themes, and Dark/Light mode adaptivity.

---

### 📡 API Reference

Default listening port is `8080`. Include authorization header in requests:
```http
Authorization: Bearer <YOUR_API_TOKEN>
Content-Type: application/json
```

#### 1. Send SMS (POST `/api/v1/send`)
**Request Body**:
```json
{
  "phone": "+8613800138000",
  "message": "Hello from CanarySMS Gateway Node!"
}
```
**Response (200 OK)**:
```json
{
  "success": true,
  "messageId": "csms_9f83a21b",
  "status": "SENT",
  "error": null
}
```

#### 2. Health Check (GET `/api/v1/health`)
```json
{
  "status": "OK",
  "uptimeMs": 3600000,
  "version": "1.0.0"
}
```

#### 3. SIM Status (GET `/api/v1/sim-status`)
```json
{
  "carrier": "China Mobile",
  "state": "READY",
  "simSlot": 0,
  "hasPermission": true
}
```

---

### 🌐 Cloudflare Tunnel Setup

1. Install `cloudflared` on your server or local PC.
2. Run the forwarding command:
   ```bash
   cloudflared tunnel --url http://<ANDROID_IP>:8080
   ```
3. Use the generated HTTPS URL (e.g. `https://xxx.trycloudflare.com`) for remote API calls.

---

### 📄 License

Licensed under the [Apache License 2.0](LICENSE).  
Copyright © 2026 尹嘉骐 (Yinjiaqi). All Rights Reserved.
