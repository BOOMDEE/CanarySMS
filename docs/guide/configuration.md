# 配置与权限

## 应用设置

设置通过 Android DataStore 保存，当前默认值如下：

| 配置 | 默认值 | 作用 |
| --- | --- | --- |
| 服务开关 | `true` | 是否启用网关服务 |
| API 端口 | `8080` | Ktor HTTP 服务端口 |
| API Token | 首次读取时生成 | 发送接口认证 |
| 每日上限 | `500` | 当天可发送短信数量上限 |
| 每分钟限流 | `30` | 同一客户端 IP 每分钟请求上限 |
| 开机自启 | `true` | 开机完成后启动服务 |
| Cloudflare Tunnel | `false` | Tunnel 页面中的启用状态 |
| Tunnel Token / 自定义 URL | 空 | 保存 Tunnel 配置 |

深色模式、动态配色等 UI 选项也保存在同一 DataStore 中。

## Android 权限

Manifest 声明了发送短信、读取电话状态、联网、读取网络状态、前台服务、通知、开机完成和忽略电池优化相关权限。Android 运行时是否弹窗、以及设备厂商的后台限制，仍取决于系统版本和设备策略。

请只给设备和服务需要的权限，并避免把 API Token、Tunnel Token 写入截图、Issue 或公共日志。

## Token 建议

应用会在使用内置默认值时生成随机 Token。部署后应从设置页确认 Token，并在客户端通过 HTTPS/Tunnel 传输；不要使用 README 示例中的占位符作为真实密钥。
