# RickLou Notes

A simple, efficient, local-first Android note-taking app, heavily customized from [farmerbb/Notepad](https://github.com/farmerbb/Notepad) (Apache License 2.0). Package `com.ricklou.notes`, version 3.0.6 (122).

---

## English

### Features

| Feature | Description |
|---|---|
| Modified time shown | The note list shows the date `yyyy/MM/dd` on the first line and the time `HH:mm` on the second (enabled by default) |
| Edit on open | Opening a note enters edit mode directly, no pencil tap required (enabled by default) |
| In-app file browser | Replaces the system SAF picker; browses the whole `/storage/emulated/0/`, including dot-files and `.nomedia` folders |
| Switchable line endings | Choose Unix/Linux (LF) or Windows (CRLF) before exporting a `.txt` |
| Batch export | Multi-select notes and export them all as `.txt` in one tap |
| Backup & restore | Full JSON backup and one-tap restore |
| Markdown support | Markdown / HTML rendered preview |
| Copy full text | One-tap menu item to copy the whole note to the clipboard |
| Pin notes | Pin important notes to the top; pinned titles are shown in red |
| Localized in Chinese | Full Simplified Chinese translation, plus a `values-zh-rSG` locale |

It also includes creating/editing/deleting notes, draft auto-save and recovery, search, sorting by time/title, light and dark themes, font size and type settings, share/print, export file-name patterns, and right-to-left (RTL) layouts.

The app also fixes an upstream bug where the system text-selection toolbar could disappear, and adds `imePadding()` so the selection toolbar stays visible when the keyboard is open.

### Download (v3.0.6)

The pre-built APK is in the [`bins/`](bins) folder.

| File | Size | MD5 |
|---|---|---|
| `RickLouNotes-3.0.6-universal.apk` | ~2.4 MB | `36ad8314bd79a217cb3b697fcac30961` |

This is a pure Kotlin/Compose project with no native code. The universal APK runs on every supported ABI.

### Build from source

Requirements: JDK 17, Android SDK with compileSdk 36, targetSdk 35 and minSdk 21 (platform android-36 plus build-tools 36.0.0). Works on Linux, macOS and Windows.

```bash
cd source
# Write sdk.dir into local.properties or set ANDROID_HOME
export JAVA_HOME=/path/to/jdk-17
./gradlew assembleRelease
```

No keystore is shipped in this repository. Provide your own signing key through environment variables:

```bash
export KSTOREFILE=/path/to/your.keystore
export KSTOREPWD=your_store_password
export KEYALIAS=your_key_alias
export KEYPWD=your_key_password
```

The release APK is output under `app/build/outputs/apk/release/`.

### Repository layout

```
ricklou-notes/
├── README.md          # This document
├── bins/              # Pre-built release APK
└── source/            # Full Kotlin + Compose source (no native code)
```

---

## 简体中文

### 功能

| 功能 | 说明 |
|---|---|
| 显示修改时间 | 笔记列表第一行显示日期 `yyyy/MM/dd`，第二行显示时间 `HH:mm`（默认开启） |
| 点击即编辑 | 打开笔记直接进入编辑模式，无需再点铅笔按钮（默认开启） |
| 应用内文件浏览器 | 弃用系统 SAF 选择器，可遍历 `/storage/emulated/0/` 全部目录，不隐藏 `.` 开头文件，含 `.nomedia` 的目录也正常显示 |
| 换行符可切换 | 导出 `.txt` 前弹窗选择 Unix/Linux（LF）或 Windows（CRLF）换行符 |
| 多选批量导出 | 多选笔记后一键批量导出 `.txt` 到目标文件夹 |
| 备份与恢复 | JSON 全量备份 / 一键恢复 |
| Markdown 支持 | Markdown / HTML 渲染预览 |
| 复制全文 | 右上角菜单一键复制笔记全文到剪贴板 |
| 置顶笔记 | 重要笔记置顶显示，置顶标题以红色标注 |
| 简体中文 | 完整汉化，并新增 `values-zh-rSG` 简体中文（新加坡） |

其它基础能力包括新建/编辑/删除笔记、草稿自动保存与恢复、搜索、按时间/标题排序、深浅主题、字体大小与字体类型、分享/打印、导出文件名格式以及右到左（RTL）布局。

应用还修复了上游系统文本选择工具栏可能消失的问题，并通过 `imePadding()` 保证键盘弹出时选择工具栏始终可见。

### 下载（v3.0.6）

预编译 APK 位于 [`bins/`](bins) 目录。

| 文件 | 大小 | MD5 |
|---|---|---|
| `RickLouNotes-3.0.6-universal.apk` | 约 2.4 MB | `36ad8314bd79a217cb3b697fcac30961` |

本应用为纯 Kotlin/Compose 工程，无 native 代码，universal 包可在所有支持的架构上运行。

### 从源码构建

环境要求：JDK 17、Android SDK（compileSdk 36、targetSdk 35、minSdk 21，platform android-36 与 build-tools 36.0.0），Linux/macOS/Windows 均可。

```bash
cd source
# 在 local.properties 写入 sdk.dir，或设置 ANDROID_HOME
export JAVA_HOME=/你的/jdk-17/路径
./gradlew assembleRelease
```

本仓库不包含任何签名密钥，请通过环境变量提供你自己的密钥：

```bash
export KSTOREFILE=/你的/keystore/路径
export KSTOREPWD=你的仓库密码
export KEYALIAS=你的密钥别名
export KEYPWD=你的密钥密码
```

release APK 输出在 `app/build/outputs/apk/release/`。

### 目录结构

```
ricklou-notes/
├── README.md          # 本文档
├── bins/              # 预编译正式版 APK
└── source/            # 完整 Kotlin + Compose 源码（无 native 代码）
```

---

## 繁體中文

### 功能

| 功能 | 說明 |
|---|---|
| 顯示修改時間 | 筆記列表第一行顯示日期 `yyyy/MM/dd`，第二行顯示時間 `HH:mm`（預設開啟） |
| 點擊即編輯 | 開啟筆記直接進入編輯模式，無需再點鉛筆按鈕（預設開啟） |
| 應用內檔案瀏覽器 | 棄用系統 SAF 選擇器，可遍歷 `/storage/emulated/0/` 全部目錄，不隱藏 `.` 開頭檔案，含 `.nomedia` 的目錄也正常顯示 |
| 換行符可切換 | 匯出 `.txt` 前彈窗選擇 Unix/Linux（LF）或 Windows（CRLF）換行符 |
| 多選批量匯出 | 多選筆記後一鍵批量匯出 `.txt` 到目標資料夾 |
| 備份與還原 | JSON 全量備份 / 一鍵還原 |
| Markdown 支援 | Markdown / HTML 渲染預覽 |
| 複製全文 | 右上角菜單一鍵複製筆記全文到剪貼簿 |
| 置頂筆記 | 重要筆記置頂顯示，置頂標題以紅色標註 |
| 繁體中文 | 完整簡體中文漢化，並新增 `values-zh-rSG` 語系 |

其他基礎能力包括新建/編輯/刪除筆記、草稿自動儲存與還原、搜尋、按時間/標題排序、深淺主題、字體大小與字體類型、分享/列印、匯出檔名格式以及右到左（RTL）版面。

應用還修復了上游系統文字選擇工具列可能消失的問題，並透過 `imePadding()` 保證鍵盤彈出時選擇工具列始終可見。

### 下載（v3.0.6）

預編譯 APK 位於 [`bins/`](bins) 目錄。

| 檔案 | 大小 | MD5 |
|---|---|---|
| `RickLouNotes-3.0.6-universal.apk` | 約 2.4 MB | `36ad8314bd79a217cb3b697fcac30961` |

本應用為純 Kotlin/Compose 工程，無 native 程式碼，universal 包可在所有支援的架構上執行。

### 從原始碼建置

環境需求：JDK 17、Android SDK（compileSdk 36、targetSdk 35、minSdk 21，platform android-36 與 build-tools 36.0.0），Linux/macOS/Windows 均可。

```bash
cd source
# 在 local.properties 寫入 sdk.dir，或設定 ANDROID_HOME
export JAVA_HOME=/你的/jdk-17/路徑
./gradlew assembleRelease
```

本倉庫不包含任何簽章金鑰，請透過環境變數提供你自己的金鑰：

```bash
export KSTOREFILE=/你的/keystore/路徑
export KSTOREPWD=你的倉庫密碼
export KEYALIAS=你的金鑰別名
export KEYPWD=你的金鑰密碼
```

release APK 輸出於 `app/build/outputs/apk/release/`。

### 目錄結構

```
ricklou-notes/
├── README.md          # 本文件
├── bins/              # 預編譯正式版 APK
└── source/            # 完整 Kotlin + Compose 原始碼（無 native 程式碼）
```

---

## License

Licensed under the Apache License 2.0. This project is based on [farmerbb/Notepad](https://github.com/farmerbb/Notepad); see the [LICENSE](source/LICENSE) and [NOTICE](source/NOTICE) files for the full terms and attribution. Third-party dependencies (AndroidX, Compose, Koin, SQLDelight, DataStore, etc.) are copyrighted by their respective authors.

---

## Donate

**English:** If you would like to donate to me:

**简体中文：** 如果你想捐赠支持我：

**繁體中文：** 如果你想捐贈支持我：

- USDT (BEP20): `0xf411865df639a6c39ba628856c4b193a3f7779a0`
- USDT (TRC20): `TCcHxQaE9As3a2nUBPYXXgue4HsPeHot8s`
- USDT (ERC20): `0xf411865df639a6c39ba628856c4b193a3f7779a0`
- HKD (FPS): Bank `930 EPAYLINKS TECHNOLOGY CO., LIMITED`; Account `ricklou2@outlook.com`
