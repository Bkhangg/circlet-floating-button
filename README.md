# Circlet Floating Button · Nút nổi Circlet

<p align="center">
  <img src="docs/logo.svg" width="120" alt="Circlet Floating Button" />
</p>

<p align="center">
  <a href="../../releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/Bkhangg/circlet-floating-button?label=download&style=for-the-badge" /></a>
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-blue?style=for-the-badge" /></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=for-the-badge&logo=android&logoColor=white" />
</p>

<p align="center">
  <b>A floating button on your screen to open Circle to Search and translate the screen instantly</b><br/>
  Android 8.0+ · No root · No Internet permission · No data collected
</p>

<p align="center">
  <b>English</b> · <a href="#tiếng-việt">Tiếng Việt</a>
</p>

> **Fork note:** Circlet Floating Button is an independent fork/rewrite of the floating-button idea from [Circlet](https://github.com/ankitchanki/CTS) by **ankitchanki** (GPL-3.0). It is written from scratch in plain Java, contains no Circlet source code, is licensed under MIT, and works **without Circlet installed**. If Circlet happens to be installed, it is only used as a fallback when the direct call fails.

This app **does not need Circlet**: it triggers Google's Circle to Search directly the same way Circlet does (it asks the system to start an assistant session with `omni.entry_point = 1`; no root or Shizuku needed when Google is the default assistant). The app draws a 4-colour floating circle over other apps; **tapping it translates the screen right away via Circle to Search** (it opens Circle to Search and automatically taps the **Translate** chip; if Accessibility permission is off, it only opens Circle to Search), with no need to find an icon or pull down Quick Settings.

---

## Features

- 🔵 **4-colour floating button** always on top of other apps; tap it to translate the screen right away via Circle to Search (with Accessibility enabled) — **no Circlet needed**.
- ✋ **Drag to move**, drop near the left/right edge to **snap to the edge**; the position is remembered between sessions.
- 🌐 **In-app language**: English, Tiếng Việt or System default. **System default** follows the phone language and also localizes the launcher app name (`Circlet Floating Button` / `Nút nổi Circlet`) and every screen, toast, notification and Quick Settings tile.
- 📳 **Light vibration** when you tap the button.
- 🔁 **Restores itself after a restart** if it was on before.
- 🔔 **Turn off quickly** from the notification, from the button in the app, or from the **Quick Settings tile**.
- ⚡ **Quick Settings tile "Circlet Floating Button"**: pull down the notification shade → edit tiles → add the tile to toggle the floating button from Quick Settings; the tile lights up while the button is on.
- 🖊️ **Translate screen now**: tap **Translate screen now** in the app, **long-press** the floating button or choose **Translate screen** in the notification — the app opens Circle to Search and taps the **Translate** chip for you (requires Accessibility permission for the app).
- 🎨 **Material 3 (Material You) UI**: tonal surfaces, rounded cards, pill buttons, Material switches, a compact app bar and dynamic colours from the wallpaper on Android 12+ (falls back to the Material 3 blue palette).
- ☰ **Sidebar menu**: the **Overview** page keeps only status and main actions (turn the floating button on/off, open Circle to Search, translate the screen); the guide, permissions & privacy, credits and license live on their own pages in the hamburger menu, along with the **Settings** page for language.
- 🎚️ **"Translate right on tap" switch**: on = tapping the floating button translates the screen immediately; off = tapping only opens Circle to Search. The choice is remembered and shown right on the card.
- 🪶 **Lightweight**: plain Java, no AndroidX/Kotlin, no ads, no analytics, no Internet permission.

## Requirements

1. **Android 8.0+ (API 26+)**.
2. **Google app** updated (with Circle to Search) and **Google set as the default assistant** (Settings → Apps → Default assistant → Google). The app shows this status in the **CIRCLE TO SEARCH** card.
3. **No Circlet, Shizuku or root required.**

## Download & install

1. Download the latest APK from [**Releases**](../../releases/latest) (`NutNoiCirclet-vX.Y.Z.apk`). The badge at the top always points to the newest release.
2. Open **Circlet Floating Button / Nút nổi Circlet** → tap **Turn on floating button / Bật nút nổi**.
3. When Android opens the settings page, allow **Display over other apps / Hiển thị trên ứng dụng khác** (and allow notifications if asked).
4. Go back to the app — the 4-colour circle appears at the right edge of the screen.

The app also has **Open Circle to Search now** and (if Google is not the default assistant yet) **Set Google as assistant**.

### Enable Accessibility for Translate screen (optional)

The **Translate screen** feature uses an accessibility service to tap the **Translate** chip in Circle to Search for you:

1. In the app, tap **Translate screen now** → **App settings** → **⋮ (3 dots)** → **Allow restricted settings** (Android 13+ asks this for apps installed from an APK).
2. Back in the app → **Translate screen now** → **Accessibility** → **Downloaded apps** → turn on **Translate screen · Circlet Floating Button / Dịch màn hình · Nút nổi Circlet**.
3. Back in the app, **Accessibility permission** shows **Enabled / Đã bật**.

The service is only active for a few seconds right after you ask to translate: it finds the **Translate** chip in Google's window and taps it. It does not read, store or send screen content (the app has no Internet permission).

## Language

Open **☰ → Settings / Cài đặt → Language / Ngôn ngữ**:

| Option | What it does |
| --- | --- |
| **System default / Theo hệ thống** | Follows the phone language; the app name and all UI switch between English and Vietnamese automatically |
| **Tiếng Việt** | Use Vietnamese for the app UI, app name, notifications, tile and accessibility label |
| **English** | Use English for the app UI, app name, notifications, tile and accessibility label |

The default strings are English and the Vietnamese translations are in `res/values-vi/`. On Android 13+ the choice is also applied through `LocaleManager` (`android:localeConfig`), so the launcher label follows the selected language where the launcher supports per-app locales.

## How to use

| Action | Result |
| --- | --- |
| **Tap** the 4-colour circle ("Translate right on tap" switch on) | Translates right away: opens Circle to Search and taps **Translate** (only opens Circle to Search if Accessibility is off) |
| **Tap** the 4-colour circle (switch off) | Opens Circle to Search only |
| **Long-press** the circle | Translates the screen right away |
| **Press & drag** the button | Moves the button anywhere |
| Drop near the left/right edge | Snaps to the edge and saves the position |
| **Translate screen now** (in the app) | Opens Circle to Search and taps **Translate** (needs Accessibility) |
| **Toggle** from Quick Settings | Pull down the notification shade → tap the **Circlet Floating Button** tile |
| **Turn off** in the app | Open the app → tap **Turn off floating button** |
| **Turn off** from the notification | Pull down the notification → tap **Turn off** |
| **Translate** from the notification | Pull down the notification → tap **Translate screen** |
| Restart the phone | The button turns back on if it was on before |

**Tips:**

- To keep the button out of the way, drag it near the top edge, lower down, or snap it to the left/right edge.
- If tapping does nothing: check that Google is still the default assistant and that Circle to Search works (try long-pressing Home or **Open Circle to Search now** in the app).
- On Xiaomi/HyperOS, if the button is killed in the background: open Settings → Apps → Circlet Floating Button and enable **Autostart** and set battery saver to **No restrictions**.

## Permissions & privacy

| Permission | Why |
| --- | --- |
| `SYSTEM_ALERT_WINDOW` | Draw the floating button over other apps |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Keep the floating button running (with a notification) |
| `POST_NOTIFICATIONS` | Show the floating button controls in the notification shade |
| `RECEIVE_BOOT_COMPLETED` | Turn the button back on after a restart |
| `VIBRATE` | Light vibration when tapping the button |
| Accessibility service (optional, you enable it) | Find and tap the **Translate** chip in Circle to Search when you choose to translate the screen |

- **No `INTERNET` permission** → the app cannot send data anywhere, has no ads and no tracking.
- No root, no Shizuku, no Circlet required.
- On tap, the app calls the system `VoiceInteractionManagerService.showSessionFromSession` with `omni.entry_point = 1` (using the bundled `HiddenApiBypass` library to reach the hidden API); nothing is sent off the device.
- The accessibility service works only for a few seconds after you choose to translate; it only inspects Google app windows to find and tap the **Translate** chip and does not collect or transmit data.

## How it works

- `FloatingService` is a `specialUse` foreground service that adds `BubbleView` to `WindowManager` with `TYPE_APPLICATION_OVERLAY`.
- `CircleTileService` is the Quick Settings tile (`TileService`): tap to toggle the floating button and refresh its state (if overlay permission is missing it opens the app to grant it).
- `BubbleView` draws the white circle and Google-style 4-colour ring itself using `Canvas`.
- `CircleSearchTrigger` calls `IVoiceInteractionManagerService.showSessionFromSession(null, bundle, 7)` directly (Android 14+ adds `"hyperOS_home"`) with `omni.entry_point = 1`, retrying up to 3 times; only if that still fails and Circlet is installed does it fall back to Circlet.
- `ScreenTranslator` groups opening Circle to Search and the **Translate screen** flow: if Accessibility is enabled it tells `TranslateService` to wait for the **Translate** chip in Google's window.
- `TranslateService` (optional accessibility service) scans Google app windows for a few seconds, finds the **Translate / Dịch** chip in Circle to Search and taps it; if not found it shows a hint to tap it yourself.
- `LocaleHelper` stores the language choice in `SharedPreferences` (`float_prefs`), wraps service contexts and on Android 13+ calls `LocaleManager.setApplicationLocales`, so resources and the app label switch language.
- `MainActivity` is localized with string resources (`res/values/` English, `res/values-vi/` Vietnamese), keeps the current page across `recreate()` and handles system bar insets.
- The button position is saved in `SharedPreferences` (`float_prefs`).
- `BootReceiver` restores the button after `BOOT_COMPLETED`.

## Project structure

```
AndroidManifest.xml                 localized labels + localeConfig
app.properties                      versionCode, versionName, minSdk
res/
  values/colors.xml
  values/strings.xml                default (English) strings for the whole app
  values-vi/strings.xml             Vietnamese strings
  xml/accessibility_service_config.xml
  xml/locales_config.xml            locales: en, vi
  drawable/ic_launcher_foreground.xml
  drawable/ic_tile_circle.xml       Quick Settings tile icon
  mipmap-anydpi-v26/ic_launcher.xml
java/com/bkggds/circlefloat/
  MainActivity.java                 control UI + sidebar (Overview, Settings, Guide, Privacy, About)
  LocaleHelper.java                 in-app language (system / vi / en)
  CircleTileService.java            Quick Settings tile toggle
  FloatingService.java              floating button service (tap, long-press, drag)
  BubbleView.java                   draws the 4-colour floating button
  BootReceiver.java                 restore after reboot
  CircleSearchTrigger.java          direct system Circle to Search call
  ScreenTranslator.java             open Circle to Search + translate flow
  TranslateService.java             accessibility service that taps Translate
libs/
  hiddenapibypass.jar               hidden-API helper (LSPosed, Apache-2.0)
build.sh                            build APK without Gradle
docs/logo.svg
```

## Building

Requirements: JDK 17 (`javac`), `aapt2`, `d8`, `apksigner`, `python3`, `keytool` and the Android 36 `android.jar` (Android SDK Platform 36).

```bash
# SDK_JAR can point to any Android API 36 android.jar
SDK_JAR=/path/to/android.jar bash build.sh
# Output: build/app.apk
```

The script creates a keystore in `keys/` if none exists (releases are signed with `~/.buddy/keys/apps.jks`, alias `apps`). Bump `versionCode` and `versionName` in `app.properties` for each release.

## Credits & license

- App source code: [MIT License](LICENSE).
- **Circlet** — © ankitchanki, GPL-3.0, itself forked from [parallelcc/MiCTS](https://github.com/parallelcc/micts): https://github.com/ankitchanki/CTS. This project is an independent fork/rewrite of the floating-button idea; it contains no Circlet source code and Circlet is not required.
- [HiddenApiBypass](https://github.com/LSPosed/HiddenApiBypass) — © LSPosed, Apache-2.0 (bundled in `libs/hiddenapibypass.jar`).
- Circle to Search and Google trademarks belong to Google LLC. This project is not affiliated with Google or the Circlet author.

---

<a id="tiếng-việt"></a>

# Nút nổi Circlet · Circlet Floating Button

<p align="center">
  <img src="docs/logo.svg" width="120" alt="Nút nổi Circlet" />
</p>

<p align="center">
  <a href="../../releases/latest"><img alt="Bản phát hành mới nhất" src="https://img.shields.io/github/v/release/Bkhangg/circlet-floating-button?label=tải%20về&style=for-the-badge" /></a>
  <a href="LICENSE"><img alt="Giấy phép: MIT" src="https://img.shields.io/badge/giấy%20phép-MIT-blue?style=for-the-badge" /></a>
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3ddc84?style=for-the-badge&logo=android&logoColor=white" />
</p>

<p align="center">
  <b>Nút nổi trên màn hình để mở Circle to Search và dịch màn hình ngay</b><br/>
  Android 8.0+ · Không cần root · Không có quyền Internet · Không thu thập dữ liệu
</p>

<p align="center">
  <a href="#circlet-floating-button">English</a> · <b>Tiếng Việt</b>
</p>

> **Ghi chú fork:** Nút nổi Circlet là bản fork/viết lại độc lập dựa trên ý tưởng nút nổi của [Circlet](https://github.com/ankitchanki/CTS) do **ankitchanki** phát triển (GPL-3.0). App được viết lại từ đầu bằng plain Java, không chứa mã nguồn Circlet, phát hành theo giấy phép MIT và **không cần cài Circlet**. Nếu máy có cài Circlet, app chỉ dùng Circlet làm phương án dự phòng khi gọi trực tiếp thất bại.

App **độc lập, không cần cài Circlet**: app tự gọi thẳng Circle to Search của Google (cùng cách Circlet dùng: nhờ hệ thống mở phiên trợ lý với `omni.entry_point = 1`, không cần root/Shizuku khi Google là trợ lý mặc định). App vẽ một nút nổi tròn 4 màu luôn nằm trên màn hình; **chạm vào là dịch màn hình ngay qua Circle to Search** (mở Circle to Search rồi tự bấm nút **Dịch**; nếu chưa bật quyền Trợ năng thì chỉ mở Circle to Search như bình thường), không cần tìm icon hay kéo Quick Settings.

## Tính năng

- 🔵 **Nút nổi 4 màu** luôn trên các ứng dụng khác, chạm là dịch màn hình ngay qua Circle to Search (khi đã bật quyền Trợ năng) — **không cần Circlet**.
- ✋ **Kéo để di chuyển**, thả gần mép trái/phải để **bám cạnh**; vị trí được ghi nhớ giữa các lần dùng.
- 🌐 **Đổi ngôn ngữ trong app**: English, Tiếng Việt hoặc Theo hệ thống. **Theo hệ thống** sẽ tự động theo ngôn ngữ của máy, đồng thời đổi cả tên ứng dụng ngoài màn hình chính (`Circlet Floating Button` / `Nút nổi Circlet`) và toàn bộ giao diện, thông báo, toast, ô Quick Settings, nhãn Trợ năng.
- 📳 **Rung nhẹ** khi chạm nút.
- 🔁 **Tự bật lại sau khi khởi động lại máy** nếu bạn đã bật trước đó.
- 🔔 **Tắt nhanh** từ thông báo, từ nút trong app hoặc từ **ô Quick Settings**.
- ⚡ **Ô Quick Settings "Nút nổi Circlet"**: kéo thanh thông báo xuống → **sửa ô** → thêm ô vào bảng để bật/tắt nút nổi ngay từ bảng điều khiển nhanh; trạng thái ô sáng lên khi nút nổi đang bật.
- 🖊️ **Dịch màn hình ngay**: bấm **Dịch màn hình ngay** trong app, **giữ lâu** nút nổi hoặc chọn **Dịch màn hình** ở thông báo — app mở thẳng Circle to Search rồi tự bấm nút **Dịch** (cần bật quyền Trợ năng cho app).
- 🎨 **Giao diện Material 3 (Material You)**: nền tông màu (tonal surface), thẻ bo tròn, nút pill, công tắc Material, thanh tiêu đề gọn nhẹ và tự lấy bảng màu động theo hình nền trên Android 12+ (fallback bảng màu xanh Material 3).
- ☰ **Menu sidebar**: trang **Tổng quan** chỉ còn trạng thái và thao tác chính (bật/tắt nút nổi, mở Circle to Search, dịch màn hình); hướng dẫn sử dụng, quyền & quyền riêng tư, ghi công và giấy phép được gom vào các trang riêng trong menu hamburger, cùng trang **Cài đặt** để chọn ngôn ngữ.
- 🎚️ **Công tắc "Dịch ngay khi chạm nút nổi"**: bật = chạm nút nổi là dịch màn hình ngay; tắt = chạm nút nổi chỉ mở Circle to Search. Trạng thái được ghi nhớ và hiển thị ngay trong thẻ.
- 🪶 **Nhẹ**: plain Java, không AndroidX/Kotlin, không quảng cáo, không analytics, không quyền Internet.

## Yêu cầu

1. **Android 8.0+ (API 26+)**.
2. **Google app** đã cập nhật (có Circle to Search) và **Google là trợ lý mặc định** của máy (Cài đặt → Ứng dụng → Trợ lý mặc định → Google). App hiển thị trạng thái này ngay trong thẻ **CIRCLE TO SEARCH**.
3. **Không cần cài Circlet, không cần Shizuku hay root.**

## Tải về & cài đặt

1. Tải APK mới nhất tại [**Releases**](../../releases/latest) (file `NutNoiCirclet-vX.Y.Z.apk`). Badge ở đầu trang luôn trỏ tới bản phát hành mới nhất.
2. Mở app **Nút nổi Circlet / Circlet Floating Button** → bấm **Bật nút nổi**.
3. Khi Android mở trang cài đặt, bật **Hiển thị trên ứng dụng khác** (nếu được hỏi quyền thông báo thì cho phép).
4. Quay lại app — nút tròn 4 màu sẽ xuất hiện ở mép phải màn hình.

Trong app có nút **Mở Circle to Search ngay** và (nếu Google chưa phải trợ lý mặc định) nút **Đặt Google làm trợ lý**.

### Bật quyền Trợ năng cho tính năng Dịch màn hình (tùy chọn)

Tính năng **Dịch màn hình** cần một accessibility service của app để bấm nút **Dịch** trong Circle to Search thay bạn:

1. Trong app, bấm **Dịch màn hình ngay** → chọn **Cài đặt ứng dụng** → bấm **⋮ (3 chấm)** → **Cho phép cài đặt bị hạn chế** (Android 13+ hỏi bước này với app cài từ APK).
2. Quay lại app → bấm **Dịch màn hình ngay** → chọn **Trợ năng** → **Ứng dụng đã tải xuống** → bật **Dịch màn hình · Nút nổi Circlet**.
3. Quay lại app: mục **Quyền Trợ năng** sẽ hiện **Đã bật**.

App chỉ dùng quyền này khi bạn bấm dịch: tìm nút **Dịch** trong cửa sổ của Google rồi bấm vào đó, không đọc, không lưu và không gửi nội dung màn hình đi đâu (app không có quyền Internet).

## Ngôn ngữ

Mở **☰ → Cài đặt → Ngôn ngữ**:

| Lựa chọn | Tác dụng |
| --- | --- |
| **Theo hệ thống** | Tự động theo ngôn ngữ của máy; tên ứng dụng và toàn bộ giao diện chuyển giữa tiếng Anh và tiếng Việt |
| **Tiếng Việt** | Dùng tiếng Việt cho giao diện, tên ứng dụng, thông báo, ô Quick Settings và nhãn Trợ năng |
| **English** | Dùng tiếng Anh cho giao diện, tên ứng dụng, thông báo, ô Quick Settings và nhãn Trợ năng |

Chuỗi mặc định là tiếng Anh (`res/values/strings.xml`), bản dịch tiếng Việt nằm ở `res/values-vi/strings.xml`. Trên Android 13+, lựa chọn còn được áp dụng qua `LocaleManager` (`android:localeConfig`) để tên ứng dụng ngoài màn hình chính đổi theo ngôn ngữ đã chọn khi launcher hỗ trợ.

## Hướng dẫn sử dụng

| Thao tác | Kết quả |
| --- | --- |
| **Chạm** nút tròn 4 màu (công tắc **Dịch ngay** đang bật) | Dịch màn hình ngay: mở thẳng Circle to Search rồi tự bấm nút **Dịch** (nếu chưa bật Trợ năng: chỉ mở Circle to Search) |
| **Chạm** nút tròn 4 màu (công tắc **Dịch ngay** đang tắt) | Chỉ mở Circle to Search |
| **Giữ lâu** nút tròn | Cũng là dịch màn hình ngay |
| **Giữ & kéo** nút | Di chuyển nút đến bất kỳ đâu |
| **Thả gần mép trái/phải** | Nút bám cạnh trái/phải, lưu vị trí |
| **Dịch màn hình ngay** (trong app) | Mở Circle to Search và tự bấm nút **Dịch** (cần quyền Trợ năng) |
| **Bật/tắt** từ Quick Settings | Kéo thanh thông báo → bấm ô **Nút nổi Circlet** |
| **Tắt** trong app | Mở app → bấm **Tắt nút nổi** |
| **Tắt** từ thông báo | Kéo thông báo → bấm **Tắt nút nổi** |
| **Dịch** từ thông báo | Kéo thông báo → bấm **Dịch màn hình** |
| Khởi động lại máy | Nút tự bật lại nếu trước đó đang bật |

**Mẹo:**

- Muốn nút không che nội dung: kéo nút lên gần cạnh trên hoặc xuống thấp, hoặc bám cạnh trái/phải.
- Nếu bấm nút mà không có gì xảy ra: kiểm tra Google còn là trợ lý mặc định và Circle to Search đang hoạt động (thử giữ nút Home hoặc bấm **Mở Circle to Search ngay** trong app).
- Trên Xiaomi/HyperOS, nếu nút bị hệ thống tắt nền: mở *Cài đặt → Ứng dụng → Nút nổi Circlet* và bật **Tự khởi động** + chọn tiết kiệm pin **Không hạn chế**.

## Quyền và quyền riêng tư

| Quyền | Dùng để |
| --- | --- |
| `SYSTEM_ALERT_WINDOW` | Hiển thị nút nổi trên các ứng dụng khác |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Giữ nút nổi luôn hoạt động (có thông báo) |
| `POST_NOTIFICATIONS` | Hiện thông báo điều khiển nút nổi |
| `RECEIVE_BOOT_COMPLETED` | Tự bật lại nút sau khi khởi động lại máy |
| `VIBRATE` | Rung nhẹ khi chạm nút |
| Accessibility service (tùy chọn, bạn tự bật) | Tìm và bấm nút **Dịch** trong Circle to Search khi bạn chọn dịch màn hình |

- **Không có quyền `INTERNET`** → app không thể gửi dữ liệu đi đâu, không quảng cáo, không theo dõi.
- Không cần root, không cần Shizuku, không cần Circlet.
- Khi chạm nút, app gọi `VoiceInteractionManagerService.showSessionFromSession` của hệ thống với `omni.entry_point = 1` (dùng thư viện `HiddenApiBypass` đi kèm để gọi API ẩn); không gửi dữ liệu ra ngoài.
- Accessibility service chỉ hoạt động vài giây ngay sau khi bạn bấm **Dịch màn hình**, chỉ xem các cửa sổ của Google app để tìm nút **Dịch** rồi bấm; không thu thập hay truyền dữ liệu.

## Cách hoạt động

- `FloatingService` là foreground service loại `specialUse`, thêm `BubbleView` vào `WindowManager` với `TYPE_APPLICATION_OVERLAY`.
- `CircleTileService` là Quick Settings tile (`TileService`): bấm để bật/tắt nút nổi, tự cập nhật trạng thái sau mỗi lần bật/tắt (nếu thiếu quyền hiển thị trên ứng dụng khác thì mở app để cấp quyền).
- `BubbleView` tự vẽ hình tròn trắng và vòng 4 màu kiểu Google bằng `Canvas`.
- `CircleSearchTrigger` gọi thẳng `IVoiceInteractionManagerService.showSessionFromSession(null, bundle, 7)` (Android 14+ thêm tham số `"hyperOS_home"`) với `omni.entry_point = 1`, thử lại tối đa 3 lần; nếu vẫn thất bại và máy có Circlet thì mới mở Circlet dự phòng.
- `ScreenTranslator` gom phần mở Circle to Search và luồng **Dịch màn hình**: nếu quyền Trợ năng đã bật, nó báo `TranslateService` chờ nút **Dịch** trong cửa sổ Google.
- `TranslateService` (accessibility service tùy chọn) quét các cửa sổ của Google app trong vài giây, tìm nút có nhãn **Dịch / Translate** trong Circle to Search rồi bấm; nếu không thấy sẽ báo để bạn tự bấm.
- `LocaleHelper` lưu lựa chọn ngôn ngữ trong `SharedPreferences` (`float_prefs`), bọc context của các service và trên Android 13+ gọi `LocaleManager.setApplicationLocales` để tài nguyên và tên ứng dụng đổi ngôn ngữ theo.
- `MainActivity` dùng chuỗi tài nguyên (`res/values/` tiếng Anh, `res/values-vi/` tiếng Việt), giữ nguyên trang đang mở khi `recreate()` và tự xử lý inset thanh hệ thống.
- Vị trí nút được lưu trong `SharedPreferences` (`float_prefs`).
- `BootReceiver` khôi phục nút sau `BOOT_COMPLETED`.

## Cấu trúc mã nguồn

```
AndroidManifest.xml                 nhãn theo ngôn ngữ + localeConfig
app.properties                      versionCode, versionName, minSdk
res/
  values/colors.xml
  values/strings.xml                chuỗi mặc định (tiếng Anh) cho toàn app
  values-vi/strings.xml             chuỗi tiếng Việt
  xml/accessibility_service_config.xml
  xml/locales_config.xml            ngôn ngữ: en, vi
  drawable/ic_launcher_foreground.xml
  drawable/ic_tile_circle.xml       biểu tượng ô Quick Settings
  mipmap-anydpi-v26/ic_launcher.xml
java/com/bkggds/circlefloat/
  MainActivity.java                 giao diện điều khiển + menu sidebar (Tổng quan, Cài đặt, Hướng dẫn, Quyền riêng tư, Về ứng dụng)
  LocaleHelper.java                 ngôn ngữ trong app (hệ thống / vi / en)
  CircleTileService.java            ô Quick Settings bật/tắt nút nổi
  FloatingService.java              service nút nổi (chạm, giữ lâu, kéo)
  BubbleView.java                   vẽ nút nổi 4 màu
  BootReceiver.java                 tự bật sau reboot
  CircleSearchTrigger.java          gọi thẳng Circle to Search của hệ thống
  ScreenTranslator.java             mở Circle to Search + luồng dịch màn hình
  TranslateService.java             accessibility service bấm nút Dịch
libs/
  hiddenapibypass.jar               thư viện gọi API ẩn (LSPosed, Apache-2.0)
build.sh                            build APK không cần Gradle
docs/logo.svg
```

## Tự build

Yêu cầu: JDK 17 (`javac`), `aapt2`, `d8`, `apksigner`, `python3`, `keytool` và `android.jar` của Android 36 (Android SDK Platform 36).

```bash
# SDK_JAR có thể trỏ tới bất kỳ android.jar API 36 nào
SDK_JAR=/duong/dan/android.jar bash build.sh
# Kết quả: build/app.apk
```

Script sẽ tự tạo keystore ở `keys/` nếu chưa có (các bản phát hành đang ký bằng `~/.buddy/keys/apps.jks`, alias `apps`). Mỗi lần phát hành bản mới, tăng `versionCode` và `versionName` trong `app.properties`.

## Giấy phép và ghi công

- Mã nguồn app này: [MIT License](LICENSE).
- **Circlet** — © ankitchanki, giấy phép GPL-3.0, forked từ [parallelcc/MiCTS](https://github.com/parallelcc/micts): https://github.com/ankitchanki/CTS. Đây là bản fork/viết lại độc lập dựa trên ý tưởng nút nổi; không chứa mã nguồn Circlet và không cần cài Circlet.
- [HiddenApiBypass](https://github.com/LSPosed/HiddenApiBypass) — © LSPosed, Apache-2.0 (đi kèm trong `libs/hiddenapibypass.jar`).
- Circle to Search và các nhãn hiệu Google thuộc về Google LLC. Dự án không liên kết với Google hay tác giả Circlet.
