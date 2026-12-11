# 本地开发

## 构建与测试

在仓库根目录执行：

```bash
./gradlew assembleDebug
./gradlew test
```

项目的 Android 构建使用 Gradle Kotlin DSL；源码编译目标为 Java 11，最低 Android API 为 26。测试目录包含 JVM/Robolectric 和 Android instrumented test 示例。

## 关键依赖

应用使用 Jetpack Compose / Material 3 构建界面，Ktor CIO 提供本地 HTTP 服务，Room 保存消息与请求日志，DataStore 保存设置，KSP 生成 Room 与 Moshi 相关代码。

## 修改 API 时

路由位于 `app/src/main/java/com/example/network/KtorHttpServer.kt`，请求和响应模型位于 `network/model/ApiModels.kt`。如果修改字段或状态码，应同步更新本页 API 文档，并补充测试；不要在源码或文档中提交真实 Token。

## 修改设置时

设置键与默认值集中在 `data/local/SettingsDataStore.kt`。涉及权限、前台服务或开机自启的变更，还需同步检查 `AndroidManifest.xml` 与 `service/` 目录。
