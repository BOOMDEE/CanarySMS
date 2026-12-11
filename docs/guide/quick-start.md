# 快速开始

## 环境要求

源码配置要求 Android API 26（Android 8.0）或更高版本；项目使用 Kotlin、Jetpack Compose 和 Gradle。请准备一台带可用 SIM 的 Android 设备，并允许应用发送短信、读取电话状态、联网和显示通知。

## 从源码构建

在仓库根目录执行：

```bash
./gradlew assembleDebug
```

构建产物位于 `app/build/outputs/apk/debug/`。随后可通过 Android Studio 安装，或使用 `adb install` 安装生成的 APK。仓库没有提供固定的 APK 发布链接。

## 启动网关

1. 在设备上打开 CanarySMS，并授予所需权限。
2. 在 Dashboard 确认服务已启用；服务由 Foreground Service 承载。
3. 在 Settings 查看或重新生成 API Token，设置端口和每日上限。
4. 从同一局域网的客户端调用 `http://<ANDROID_IP>:8080/api/v1/status`。
5. 发送短信前，使用 [HTTP API](/guide/api) 中的认证方式测试请求。

应用首次读取设置时，如果仍是内置默认值，会生成形如 `csms_<16位字符>` 的随机 Token；不要把 Token 提交到仓库或日志中。

## 最小发送示例

```bash
curl -X POST "http://<ANDROID_IP>:8080/api/v1/send" \
  -H "Authorization: Bearer <YOUR_API_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"phone":"+8613800138000","message":"CanarySMS test"}'
```

发送接口会校验 Token、手机号和消息内容，并执行每分钟与每日限流。短信及请求结果会写入本地日志。
