# 错误与限流

`POST /api/v1/send` 的主要 HTTP 状态如下：

| 状态码 | 场景 |
| --- | --- |
| `200` | 短信已交给设备发送 |
| `400` | JSON 无法解析，或缺少 `phone` / `message` |
| `401` | Token 缺失或不匹配 |
| `429` | 达到每分钟或每日上限 |
| `500` | Android 短信发送失败 |

错误响应示例：

```json
{
  "success": false,
  "messageId": null,
  "error": "Unauthorized: Invalid or missing API token"
}
```

## 限流规则

发送前先检查当天已记录的短信数量；达到 `maxDailyLimit` 后拒绝请求。随后按客户端 IP 查询最近一分钟的请求日志，达到 `rateLimitPerMinute` 后拒绝请求。默认值分别为 500 条/日和 30 次/分钟，可在设置中修改。

失败请求也会进入请求日志；短信发送失败时会保存一条 `FAILED` 消息记录，便于在应用日志页面查看和重发。
