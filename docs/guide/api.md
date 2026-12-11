# HTTP API

服务默认绑定 `0.0.0.0:8080`，端口可在应用设置中修改。JSON 接口由 Ktor ContentNegotiation 提供。

## `GET /`

返回纯文本欢迎信息，用于确认服务正在运行。正文会提示发送接口和状态接口路径。

## `GET /api/v1/status`

返回网关状态，不要求 Token。

```json
{
  "success": true,
  "status": "ONLINE",
  "version": "1.0.0",
  "todaySmsCount": 0,
  "dailyLimit": 500,
  "simStatus": "SIM 1 (READY)"
}
```

`todaySmsCount` 是当天本地记录的短信数量，`dailyLimit` 和 `simStatus` 来自设备设置与 SIM 状态。

## `POST /api/v1/send`

发送短信。请求体至少包含 `phone` 和 `message`；认证 Token 可放在 `Authorization: Bearer <TOKEN>` 请求头中，也可放在 JSON 的 `token` 或 URL 查询参数 `token` 中。生产环境建议仅使用 Authorization 请求头。

```json
{
  "phone": "+8613800138000",
  "message": "CanarySMS test"
}
```

成功响应（HTTP 200）：

```json
{
  "success": true,
  "messageId": "<device-message-id>",
  "error": null
}
```

失败响应仍使用相同的响应模型，并包含 `error` 字段。短信成功或失败都会记录到 Room 消息日志；请求还会记录客户端 IP、接口、状态码和成功标记。

## CORS 与客户端 IP

服务允许 GET、POST、OPTIONS，并允许 `Content-Type` 与 `Authorization` 请求头；CORS 配置允许任意来源。客户端 IP 优先读取 `X-Forwarded-For`，其次读取 `Remote-Host`。
