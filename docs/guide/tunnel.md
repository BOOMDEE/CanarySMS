# Cloudflare Tunnel

CanarySMS 的 Cloudflare 功能是把 Android 本地 HTTP 服务通过 `cloudflared` 暴露出去；它与本项目文档站的 Cloudflare Workers 部署完全无关。

## Quick Tunnel

在与 Android 设备同一局域网的电脑上运行：

```bash
cloudflared tunnel --url http://<ANDROID_IP>:8080
```

命令会输出一个临时 HTTPS 地址。应用内 Cloudflare 页面也会展示对应的快速隧道指引。

## Token Tunnel

如果已有 Cloudflare Tunnel Token，可在应用的 Cloudflare 页面保存 Token，然后使用应用生成的命令：

```bash
cloudflared tunnel run --token <YOUR_TUNNEL_TOKEN>
```

不要把真实 Token 写进 Shell 历史、仓库或文档。

## 反向代理注意事项

通过 Tunnel 后，API 仍然由 Android 设备上的 Ktor 服务处理；端口、Token、每日上限和 SIM 权限不会因 Tunnel 自动改变。对外开放前请先设置新的 API Token，并验证限流和设备日志。
