# auto-brightness-tile

一个极小的安卓「自动亮度」快捷设置磁贴（Quick Settings Tile）App —— 给 **原生/LineageOS 这类 AOSP 系统**用的（这些系统把自动亮度开关做进了亮度条，快捷面板里没有独立磁贴）。

- 包名：`com.caiixa.abtile`
- 版本：v1.0
- minSdk 29（Android 10），targetSdk 35
- 无第三方依赖，纯 Java，~150 行

## 做了什么

| 文件 | 说明 |
|---|---|
| `src/com/caiixa/abtile/AutoBrightnessTileService.java` | `TileService`：`onStartListening()` 与 `onClick()` 后都重新读 `Settings.System.SCREEN_BRIGHTNESS_MODE`，点击时 `putInt` 取反并立刻 `updateTile()`，所以图标状态永远与系统实际一致 |
| `src/com/caiixa/abtile/MainActivity.java` | 引导页：显示状态 + 「添加到快捷设置」(Android 13+ 的 `StatusBarManager.requestAddTileService`)、跳转「修改系统设置」授权页、直接切换 |
| `AndroidManifest.xml` | 声明 `WRITE_SETTINGS`；Tile 服务带 `BIND_QUICK_SETTINGS_TILE` 权限和 `android.service.quicksettings.action.QS_TILE` intent-filter |

## 安装（手机上）

1. 装 APK（从 Releases 下载 `app-signed.apk`）。
2. 授予「修改系统设置」权限：
   - 有电脑/ADB：`adb shell appops set com.caiixa.abtile WRITE_SETTINGS allow`
   - 或手机里：打开 App → 点「授予「修改系统设置」权限」→ 在设置页里允许。
3. 打开 App → 点 **「添加到快捷设置」** → 系统弹框点「添加」。
   （Android 12 及以下没有该按钮接口：手动长按快捷面板空白处进入编辑，把「自动亮度」拖上去。）
4. 完成。展开快捷面板点一下即可开/关自动亮度。

## 兼容性

- ✅ 类原生（LineageOS / Pixel / AOSP 系）：读写的是 AOSP 的 `SCREEN_BRIGHTNESS_MODE`，正常。
- ⚠️ 深度定制系统（MIUI/HyperOS、ColorOS、OriginOS、鸿蒙等）：这些系统的“自动亮度”常走自己的设置项，磁贴可能不同步或无效（未在真机验证）。
- 不需要 root。

## 构建（Windows，无需 Android Studio）

依赖：Android build-tools 35（aapt2 / d8 / zipalign / apksigner）+ platform-35 的 `android.jar`（从 dl.google.com 的 SDK 仓库下载，放 `D:\Android\sdk\`）。
见 `build.sh`（路径按自己环境改）。步骤：
`aapt2 compile/link` → `javac` → `d8` → 把 `classes.dex` 塞进 APK → `zipalign` → `apksigner` 签名。

签名的 keystore 未纳入仓库（自己 `keytool -genkeypair` 生成即可）。

## License

MIT
