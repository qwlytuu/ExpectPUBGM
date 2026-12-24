# 期望 PUBG DATA — Android MVP

这是第一版可运行的 Android Studio 项目源码，采用 Kotlin + Jetpack Compose。

## 当前已实现
- 暗黑紫色科技风 UI
- 首页与全球地区版本选择器
- 玩家数据展示页（演示数据）
- 游戏资料库入口页
- 资讯页、个人工作台
- 底部导航

## 当前尚未接入
- PUBG 官方/授权战绩 API
- 实时版本资讯接口
- Room 持久化与 Firebase 云同步
- 完整多语言资源
- 枪械、地图、载具的已核实完整参数

所有展示战绩均为演示数据，不代表真实账号数据。不同地区/版本资料应分别校验。该应用为独立第三方工具，与 PUBG 官方无隶属关系。

## 如何生成 APK
1. 在电脑安装 Android Studio（建议最新稳定版）。
2. 解压项目并在 Android Studio 中选择 Open，打开 `ExpectPUBGData` 文件夹。
3. 等待 Gradle Sync 完成（需要网络下载 Android Gradle Plugin 和依赖）。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. APK 通常生成在 `app/build/outputs/apk/debug/app-debug.apk`。

最低 Android 版本：Android 8.0（API 26）。
