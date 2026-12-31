# 一键投屏 · 极米（XGIMI）Z6X 第五代 Miracast 快捷入口

> 一个 13 KB 的 Android 小工具：在极米投影仪上点一下，就能进入系统自带的 Miracast 无线显示接收页，Windows 按 `Win + K` 即可投屏。
>
> 仅用于自己的设备。本项目与极米科技（XGIMI）没有隶属关系。

## 背景（为什么需要它）

极米 Z6X 第五代（GMUI 6.0 / Android 11）默认桌面和设置里**没有明显的「无线显示 / Miracast 接收」入口**。
实测发现系统里其实一直带着接收端页面 `com.xgimi.wirelessscreen/com.xgimi.wfd.WifiDisplayActivity`，
只是入口被藏了起来：

- 桌面上的「极米投屏」App 主要提供 AirPlay / DLNA / 华为 Cast+ 等投屏方式，**点进去不会直接开启 Miracast 等待页**；
- 只有发一个特定广播/Intent `com.xgimi.NEWMIRACAST` 才能唤起真正的 Miracast 接收页；
- 页面拉起来之后，投影仪会临时关闭普通 Wi-Fi、建立 P2P 直连（Miracast 技术本身如此），几秒到十几秒后再切回。

所以本 App 做的事情非常纯粹：

```
打开 App  →  发送 Intent(com.xgimi.NEWMIRACAST)  →  投影仪进入 Miracast 等待页  →  Windows Win+K 连接
```

## 功能

- 桌面图标「**一键投屏**」，点击后立刻跳转到系统的 Miracast 接收页并自动退出（不驻留后台）。
- 优先使用系统注册的隐式 Intent `com.xgimi.NEWMIRACAST`；如果某些固件版本没有注册，则回退到显式组件 `com.xgimi.wirelessscreen/com.xgimi.wfd.WifiDisplayActivity`。
- 两者都找不到时用 Toast 提示错误信息，不崩溃。
- 不申请任何网络/蓝牙/存储权限，不修改系统设置，不 Root，不刷机。

## 兼容性

| 设备 / 系统 | 状态 | 说明 |
|---|---|---|
| 极米 Z6X 第五代（`Product_lieying2` / `dragon_healthy`，Android 11 / GMUI 6.0 / 固件 v1.2.18） | ✅ 已验证 | 目标设备 |
| 其他极米 GMUI 5/6 机型 | ❓ 未验证 | 只要固件里有 `WifiDisplayActivity` 应该可用；欢迎反馈 |
| 原生 Android TV / Google TV | ❌ 不适用 | 这是厂商定制入口，非 AOSP 标准 |

## 安装

### 方式 A：直接安装已构建的 APK

1. 从本仓库的 Releases 下载 `MirrorQuick.apk`（或自行构建，见下）。
2. 传到投影仪（U 盘 / 局域网文件管理 / `adb install` 均可）：

```bash
adb install -r MirrorQuick.apk
```

3. 在投影仪的应用列表里找到「**一键投屏**」即可。

### 方式 B：从源码构建

项目没有外部依赖，只需要 Android SDK（`platform-30` 及以上、`build-tools` 含 aapt2 / d8 / zipalign / apksigner）和 JDK 17（或 8）。

```bash
# 1. 编译资源 + 链接清单
aapt2 compile --dir app/src/main/res -o out/res.zip
aapt2 link -o out/base.apk --manifest app/src/main/AndroidManifest.xml \
  -I "$ANDROID_HOME/platforms/android-30/android.jar" --java gen \
  --min-sdk-version 26 --target-sdk-version 30 out/res.zip

# 2. 编译 Java
javac -source 8 -target 8 -bootclasspath "$ANDROID_HOME/platforms/android-30/android.jar" \
  -d out/classes gen/local/xgimi/mirrorquick/R.java \
  app/src/main/java/local/xgimi/mirrorquick/MainActivity.java

# 3. 转 dex
d8 --lib "$ANDROID_HOME/platforms/android-30/android.jar" --min-api 26 \
  --output out out/classes/local/xgimi/mirrorquick/*.class

# 4. 打包、对齐、签名（使用你自己的 keystore）
cp out/base.apk out/unaligned.apk && (cd out && zip -q -j unaligned.apk classes.dex)
zipalign -f 4 out/unaligned.apk out/aligned.apk
apksigner sign --ks your.keystore --out out/MirrorQuick.apk out/aligned.apk
```

> 仓库不包含签名密钥。请用 `keytool` 生成自己的 keystore 并妥善保管；自行签名需要卸载旧版才能覆盖安装不同签名的版本。

### 方式 C：在 Android Studio 中打开

也可以直接把 `app/` 当作普通 Android 模块导入（`minSdk 26`、`targetSdk 30`，无需 Gradle 插件之外的依赖）。

## 使用

1. **电脑和投影仪先连同一个 LAN**（这不是 Miracast 必需，但方便管理/ADB；Miracast 本身走 Wi-Fi P2P 直连）。
   - 管理 ADB 可参考该[项目](https://github.com/code-ant/z7x-adb) 。
2. 投影仪上点开「**一键投屏**」，屏幕会显示 Miracast 等待/搜索界面。
   - 注意：投影仪进入该页面后会**暂时断开普通 Wi-Fi 约 10–20 秒**（系统行为，P2P 建链需要）；期间网络/ADB 不可用是正常的。
   - **不要按返回键切走**：页面退到后台后系统会自动结束该页面（语音服务会发送 BACK），回到桌面等待下次打开。
3. Windows 10/11：按 `Win + K` → 选择投影仪（显示名通常是 `Z6x` 或投影仪的名称）→ 连接。
4. 退出投屏：Windows 投影栏点「断开连接」，或在投影仪上按返回键。

## 延迟优化建议

Windows 使用 Miracast 投屏延迟偏大时，可以按收益从高到低尝试：

1. **Windows 侧**：把虚拟显示器的分辨率降到 `1920×1080` 或 `1280×720`，刷新率设 30Hz；使用「复制/仅第二屏幕」而不是「扩展」；关闭 HDR 和自动 HDR。
2. **Wi-Fi 网卡**：设备管理器 → 无线网卡 → 电源管理中取消「允许计算机关闭此设备以节约电源」；确保 5GHz + 802.11ac/ax；更新显卡与 Wi-Fi 驱动。
3. **投影仪侧**：关闭蓝牙音频（A2DP 会带来 200ms+ 延迟）；画面模式切「游戏/低延迟」；关闭 MEMC 运动补偿/降噪等后处理；投屏前先手动对好焦和梯形校正，投屏时不要再触发自动校正。
4. **环境**：减少 2.4GHz 干扰；关掉其他占用带宽的下载/视频。
5. **只是看视频而不是操作屏幕**：直接用 Windows 右键「播放到设备」（DLNA），或 HDMI 有线直连。

## 注意事项 / 已知限制

- 本 App 依赖极米 GMUI 的内部 Activity 与 Intent，**不同固件版本可能失效**；升级系统后如果打不开，可用 `adb shell dumpsys package com.xgimi.wirelessscreen | grep -i wfd` 查看入口是否还在。
- 本 App 不会修改投影仪任何设置；卸载即恢复原状：

```bash
adb uninstall local.xgimi.mirrorquick
```

- 部分机型在投屏页失焦（按 Home/返回）时会自动结束页面，这属于系统投屏服务的保护逻辑。
- 请仅在**自己的设备**上使用。涉及 `adb`、停用系统包等操作的风险由使用者自行承担；本项目不涉及 Root 或刷机。

## 项目结构

```
app/
└── src/main/
    ├── AndroidManifest.xml                 清单：包名 local.xgimi.mirrorquick，minSdk 26 / targetSdk 30
    ├── java/local/xgimi/mirrorquick/
    │   └── MainActivity.java               约 35 行：发 NEWMIRACAST Intent，失败回退 WifiDisplayActivity
    └── res/
        ├── drawable/ic_launcher_foreground.xml
        ├── drawable/ic_launcher_background.xml
        └── mipmap-anydpi-v26/ic_launcher.xml   自适应桌面图标
releases/
└── MirrorQuick.apk                         已构建的 v1.0 APK（本地调试密钥签名）
```

## 许可

[MIT License](LICENSE)。欢迎提 Issue / PR 反馈其他极米机型的兼容性。
