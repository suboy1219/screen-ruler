# 屏幕直尺 · Screen Ruler

**项目介绍 / Project website:** [简体中文](https://suboy1219.github.io/suboy/tools/screen-ruler/) · [English](https://suboy1219.github.io/suboy/en/tools/screen-ruler/)

**Screen Ruler is an Android on-screen ruler for measuring small objects in millimeters or inches, with horizontal and vertical scales and physical calibration.**

> **升级提醒：本版本使用的签名与旧版 v1.0.1 不同，无法直接覆盖安装。请先记录校准参数，再卸载旧版并安装新版。卸载会清除本地校准和设置，安装后需要重新校准。**

中文 | [English](README_EN.md)

把 Android 手机屏幕变成一把随手可用的毫米直尺，适合临时测量小物件、纸片和配件。

> **升级提醒：v1.0.2 使用与 v1.0.1 不同的签名，不能直接覆盖安装。请先记录校准参数，再卸载旧版并安装新版；卸载会清除本地校准和设置，安装后需要重新校准。**

<p align="center">
  <img src="docs/screenshots/main-horizontal.png" width="270" alt="横向测量" />
  <img src="docs/screenshots/main-vertical.png" width="270" alt="纵向测量" />
</p>

## 功能

- **打开即用**：默认读取系统上报的 `xdpi` / `ydpi` 换算刻度，不强制校准。
- **横向 / 纵向**：两种刻度方向，覆盖屏幕短边与长边。
- **两条测量线**：A、B 可拖动，直接显示两点间距离（mm / in）。
- **0.1 mm 微调**：拖动之外，可用 `±0.1 mm`、`±1 mm` 按键精确移动选中的测量点。
- **三种校准方式**：
  1. 系统参数（默认，免操作）
  2. 实物校准（银行卡短边 53.98 mm / 1 元硬币 25.00 mm）
  3. 输入屏幕显示区域的实际宽高（mm）
- **本地保存**：校准结果只存在本机 `SharedPreferences`，不会上传。
- **权限说明**：只声明联网权限用于手动检查更新；不申请相机、存储等运行时权限，测量本身仍可离线使用。
- **屏幕常亮**：测量过程中不会自动熄屏。

## 截图

| 实物校准 | 系统参数 |
| --- | --- |
| <img src="docs/screenshots/calibration-reference.png" width="330" alt="实物校准" /> | <img src="docs/screenshots/calibration-system.png" width="330" alt="系统参数校准" /> |

> 截图由 Robolectric 直接渲染真实布局生成，不是手工绘制的设计稿。

## 精度说明

网页版直尺无法自动获知屏幕物理尺寸、系统缩放和浏览器缩放，所以显示的“1 厘米”往往不是真的 1 厘米；原生 App 能读取系统提供的物理像素密度，起点更好，但**不等于自动达到毫米级精度**。

实际使用建议：

1. 第一次使用时，用银行卡或硬币做一次实物校验，确认刻度。
2. 换手机、换屏、调整系统“显示大小 / 屏幕分辨率”后，重新校验。
3. 测量时让物体尽量贴近屏幕，从同一角度读数，减少视差。
4. 屏幕边缘有圆角或贴膜时，尽量避开最边缘的 1–2 mm。

## 安装

安装包：[`dist/ScreenRuler-1.0.2.apk`](dist/ScreenRuler-1.0.2.apk)（`minSdk 24`，`targetSdk 35`）

```powershell
adb install -r dist\ScreenRuler-1.0.2.apk
```

也可以把 APK 传到手机上直接点击安装。v1.0.2 与 v1.0.1 的签名不同，不能直接覆盖安装；请先记录校准参数，再卸载旧版。为方便侧载，release 包使用本机 debug 签名；正式分发前请替换为自己的 keystore。

## 使用

1. 打开应用，默认按系统参数显示刻度，顶部会标注“系统参数 · 建议校验”。
2. 拖动 A、B 两条线到物体两端，顶部实时显示距离。
3. 需要更精确时，先点选 A 或 B，再用底部按键以 0.1 mm 步进微调。
4. 点右上角状态胶囊进入校准页，选择一种方式后点“保存并应用”。

## 帮助与更新

主界面的帮助菜单提供使用说明、GitHub 项目主页和检测更新。只有主动点击检测更新时才会连接 GitHub，比较当前版本与最新正式发布版；发现新版后打开发布页手动下载。测量本身不依赖网络。

## 构建

项目使用 Java + 原生 View，无第三方运行时依赖。

本机已验证的构建环境：

- JDK 17
- Android SDK Platform 35 / Build-Tools 35.0.0
- Gradle 8.13（项目自带 wrapper）

```powershell
$env:JAVA_HOME = "D:\Android\jdk17\jdk-17.0.21+9"
$env:ANDROID_HOME = "D:\Android\SDK"
cd D:\github\screen-ruler
.\gradlew.bat assembleRelease
```

生成的 APK：

```text
app\build\outputs\apk\release\app-release.apk
dist\ScreenRuler-1.0.2.apk
```

## 测试

启动流程和界面截图都通过 Robolectric 在 JVM 上验证，不需要真机：

```powershell
.\gradlew.bat testDebugUnitTest
```

- `MainActivityLaunchTest`：启动主界面与校准页的完整生命周期，防止“点击即闪退”回归。
- `DocsScreenshotTest`：用原生图形模式渲染真实布局，输出到 `docs/screenshots/`。

## 代码结构

```text
app/src/main/java/com/toolbox/screenruler/
  MainActivity.java        主界面、测量读数、横纵切换
  RulerView.java           刻度与测量线的自绘 View
  CalibrationActivity.java 三种校准方式
  ReferenceBarView.java    实物校准用的可拖动标尺
  CalibrationPrefs.java    校准参数与持久化
  EdgeToEdge.java          刘海屏 / 系统栏适配
```

## 已知限制

- 主界面右上角“帮助”提供使用说明、GitHub 项目主页和“检查更新”。更新检查在后台线程进行，只在点击时连接 GitHub，不影响离线测量；发现新正式版后可打开发布页手动下载 APK。检查失败会显示网络提示。

- 系统上报的 `xdpi` / `ydpi` 在部分机型上不准，尤其换过屏或开启过显示缩放时，所以保留了实物校准。
- 折叠屏、平板、外接显示器可能有不同的像素密度，切换屏幕后建议重新校准。
- 没有做相机辅助测量；测量对象需要直接贴在屏幕上。
- 测量的是两点在屏幕平面上的直线距离，不适用于曲面或悬空物体。

## 变更记录

- **1.0.2**
  - 新增手动检查更新，通过本项目 GitHub Releases 比较最新正式版；发现新版后提供发布页入口。
  - 帮助菜单新增使用说明和 GitHub 项目主页。
  - 签名与 v1.0.1 不同，无法直接覆盖安装；升级前请记录校准参数并卸载旧版。
- **1.0.1**
  - 修复点击图标立即闪退：`EdgeToEdge` 在 `setContentView` 前访问 `window.getInsetsController()`，此时 `DecorView` 尚未创建，Android 11+ 会抛 `NullPointerException`。
  - 修复纵向模式 `cm` 单位与末尾刻度重叠。
  - 修复校准页“实物校准”面板使用负外边距导致内容超出屏幕左侧。
  - 增加主界面与校准页的启动测试、真实布局截图测试。
- **1.0**：首个版本。
