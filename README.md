# 计时宝 v3.0 — 项目源码

> 创作者：王广瑞 · 用心记录你的时间

---

## 一、项目简介

**计时宝**是一款用于记录加班、事假、哺乳假、年假等工时的移动端应用。支持手动记录、日历查看、统计图表、Excel 导出、数据备份恢复、7 种主题切换等功能。

- **网页版**：HTML 单文件应用，双击 index.html 即可在浏览器中使用
- **手机版**：基于 Capacitor 打包的 Android APK，可直接安装到手机

---

## 二、文件夹结构

`
计时宝_项目源码/
│
├── README.md                           ← 本说明文档
│
├── 网页版/                              ← 电脑端直接使用
│   ├── index.html                      ← 主应用文件（双击打开即用）
│   └── lib/                            ← 第三方依赖库
│       ├── echarts.min.js              ← 图表库（占比/每日/趋势图）
│       ├── fontawesome.min.css         ← 图标库（导航栏图标）
│       ├── xlsx.full.min.js            ← Excel 导出/导入
│       ├── exceljs.min.js              ← Excel 备用库
│       └── webfonts/                   ← 字体文件
│
├── APK_安装包/                          ← 可直接安装到手机
│   └── app-debug.apk                  ← Android 安装包（约 5.4 MB）
│
└── 手机版_Android源码/                   ← Android 原生工程源码
    ├── capacitor.config.json           ← Capacitor 配置
    ├── package.json                    ← Node.js 依赖声明
    ├── www/                            ← Web 资源（同网页版）
    │   ├── index.html
    │   └── lib/...
    └── android/                        ← Android 原生工程
        ├── build.gradle                ← 根构建脚本
        ├── settings.gradle
        ├── gradle.properties
        ├── gradlew / gradlew.bat       ← Gradle 构建工具
        ├── capacitor.settings.gradle
        ├── variables.gradle
        ├── local.properties            ← 本地 SDK 路径（需自行配置）
        ├── gradle/wrapper/
        │   ├── gradle-wrapper.jar
        │   └── gradle-wrapper.properties
        ├── app/                        ← 主应用模块
        │   ├── build.gradle
        │   ├── capacitor.build.gradle
        │   ├── proguard-rules.pro
        │   └── src/main/
        │       ├── AndroidManifest.xml ← 应用清单（权限、配置）
        │       ├── java/com/timekeeper/app/MainActivity.java  ← 主 Activity
        │       ├── java/com/getcapacitor/myapp/MainActivity.java
        │       ├── res/                ← 资源文件（图标、启动页、布局、样式）
        │       └── assets/             ← 构建输出（capacitor 配置）
        └── capacitor-cordova-android-plugins/  ← Cordova 兼容层
            ├── build.gradle
            └── src/main/
`

---

## 三、使用方式

### 3.1 网页版（电脑浏览器）

1. 打开 网页版/ 文件夹
2. 双击 index.html 即可在浏览器中运行
3. 推荐使用 Chrome / Edge 浏览器
4. 数据保存在浏览器 localStorage 中，清除缓存会丢失数据，请定期备份

### 3.2 手机版（Android APK）

1. 将 APK_安装包/app-debug.apk 传输到手机
2. 在手机上打开 APK 文件进行安装
3. 如提示"未知来源"，请在设置中允许安装未知应用
4. 数据保存在手机本地，卸载应用会丢失数据，请定期备份

### 3.3 重新打包 APK

`ash
# 1. 进入手机版源码目录
cd 手机版_Android源码

# 2. 安装依赖（首次）
npm install

# 3. 同步 Web 资源到 Android
npx cap sync android

# 4. 构建 APK
cd android
./gradlew assembleDebug    # Mac/Linux
gradlew.bat assembleDebug  # Windows

# 5. APK 输出位置
# android/app/build/outputs/apk/debug/app-debug.apk
`

---

## 四、功能特性

| 功能 | 说明 |
|------|------|
| 📝 记录管理 | 支持加班、事假、哺乳假、年假等类型，可自定义添加 |
| 📅 日历视图 | 按月查看，日期上显示记录类型圆点，支持类型筛选 |
| 📊 统计图表 | 占比饼图、每日柱状图、趋势折线图 |
| 🎨 7 种主题 | 海洋蓝、森林绿、暮光紫、珊瑚橙、青瓷色、极简白、深色 |
| 📤 数据导出 | 支持导出 Excel 表格、备份 JSON 文件 |
| 📥 数据恢复 | 支持从 JSON 备份或 Excel 导入数据 |
| ⏰ 补录提醒 | 可设置每日提醒时间，防止忘记记录 |
| 👤 用户设置 | 昵称、头像、签名自定义 |

---

## 五、技术栈

- **前端**：HTML5 + CSS3 + JavaScript（单文件应用）
- **图表**：ECharts 5.x
- **图标**：Font Awesome 6
- **Excel**：SheetJS (xlsx)
- **移动端**：Capacitor + Android Gradle

---

## 六、注意事项

1. **数据备份**：数据存储在浏览器 localStorage / 手机本地存储中，清除数据或卸载应用会丢失，请定期使用"备份到文件"功能导出 JSON
2. **local.properties**：重新打包 APK 时，需要在 ndroid/local.properties 中配置 Android SDK 路径，例如：sdk.dir=C\:\\Users\\xxx\\AppData\\Local\\Android\\Sdk
3. **编码**：所有文件使用 UTF-8 编码，请勿用 GBK 保存，否则 emoji 图标会变成问号
4. **浏览器兼容**：语音识别功能需要 HTTPS 或 localhost 环境，APK 中通过原生接口实现

---

> 计时宝 v3.0 | 2026年7月 | 创作者 王广瑞
