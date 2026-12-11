# 项目结构

```text
app/src/main/java/com/example/
├── data/local/       DataStore 设置
├── database/         Room 数据库、消息和请求日志 DAO
├── domain/usecase/   SIM、短信发送与限流逻辑
├── network/          Ktor HTTP 服务与 API 模型
├── presentation/     Dashboard、日志、设置和 Tunnel 页面
├── service/          Foreground Service 与开机接收器
└── ui/theme/         Material 3 主题
```

根目录的 `build.gradle.kts`、`gradle/libs.versions.toml` 和 `app/build.gradle.kts` 管理 Android 构建。`.env.example` 仅用于项目已有的 Gradle Secrets 约定；不要改写或提交本地 `.env`。

本文档站位于根目录 `docs/`，使用独立的 `docs/package.json`、`docs/package-lock.json`、`wrangler.docs.jsonc` 和 `.github/workflows/deploy-docs.yml`，不会覆盖 Android 应用构建配置。
