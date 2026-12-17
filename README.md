# Nút nổi Circlet · Circlet Floating Button

<p align="center">
  <img src="docs/logo.svg" width="120" alt="Nút nổi Circlet" />
</p>

<p align="center">
  <b>Nút nổi trên màn hình để mở Circle to Search và dịch màn hình ngay</b><br/>
  Android 8.0+ · Không cần root · Không có quyền Internet · Không thu thập dữ liệu
</p>

App **độc lập, không cần cài Circlet**: app tự gọi thẳng Circle to Search của Google (cùng cách Circlet dùng: nhờ hệ thống mở phiên trợ lý với `omni.entry_point = 1`, không cần root/Shizuku khi Google là trợ lý mặc định). App vẽ một nút nổi tròn 4 màu luôn nằm trên màn hình; **chạm vào là dịch màn hình ngay qua Circle to Search** (mở Circle to Search rồi tự bấm nút **Dịch**; nếu chưa bật quyền Trợ năng thì chỉ mở Circle to Search như bình thường), không cần tìm icon hay kéo Quick Settings.

> Ý tưởng gọi Circle to Search qua `VoiceInteractionManagerService` tham khảo từ [Circlet](https://github.com/ankitchanki/CTS) của **ankitchanki** (GPL-3.0); app này viết lại bằng plain Java và không chứa mã nguồn Circlet. Nếu máy có cài Circlet, app chỉ dùng Circlet làm phương án dự phòng khi gọi trực tiếp thất bại.

---

## Tính năng

- 🔵 **Nút nổi 4 màu** luôn trên các ứng dụng khác, chạm là dịch màn hình ngay qua Circle to Search (khi đã bật quyền Trợ năng) — **không cần Circlet**.
- ✋ **Kéo để di chuyển**, thả gần mép trái/phải để **bám cạnh**; vị trí được ghi nhớ giữa các lần dùng.
- 📳 **Rung nhẹ** khi chạm nút.
- 🔁 **Tự bật lại sau khi khởi động lại máy** nếu bạn đã bật trước đó.
- 🔔 **Tắt nhanh** từ thông báo, từ nút trong app hoặc từ **ô Quick Settings**.
- ⚡ **Ô Quick Settings "Nút nổi Circlet"**: kéo thanh thông báo xuống → **sửa ô** → kéo ô **Nút nổi Circlet** vào bảng để bật/tắt nút nổi ngay từ bảng điều khiển nhanh; trạng thái ô sáng lên khi nút nổi đang bật.
- 🌐 **Dịch màn hình ngay**: bấm **Dịch màn hình ngay** trong app, **giữ lâu** nút nổi hoặc chọn **Dịch màn hình** ở thông báo — app mở thẳng Circle to Search rồi tự bấm nút **Dịch** (cần bật quyền Trợ năng cho app).
- 🎨 **Giao diện Material 3 (Material You)**: nền tông màu (tonal surface), thẻ bo tròn, nút pill, công tắc Material, thanh tiêu đề gọn nhẹ và tự lấy bảng màu động theo hình nền trên Android 12+ (fallback bảng màu xanh Material 3).
- ☰ **Menu sidebar**: trang **Tổng quan** chỉ còn trạng thái và thao tác chính (bật/tắt nút nổi, mở Circle to Search, dịch màn hình); hướng dẫn sử dụng, quyền & quyền riêng tư, ghi công và giấy phép được gom vào các trang riêng trong menu hamburger.
- 🎚️ **Công tắc "Dịch ngay khi chạm nút nổi"**: bật = chạm nút nổi là dịch màn hình ngay; tắt = chạm nút nổi chỉ mở Circle to Search. Trạng thái được ghi nhớ và hiển thị ngay trong thẻ TRẠNG THÁI.
- 🪶 **Nhẹ**: plain Java, không AndroidX/Kotlin, không quảng cáo, không analytics, không quyền Internet.

## Yêu cầu

1. **Android 8.0+ (API 26+)**.
2. **Google app** đã cập nhật (có Circle to Search) và **Google là trợ lý mặc định** của máy (Cài đặt → Ứng dụng → Trợ lý mặc định → Google). App hiển thị trạng thái này ngay trong thẻ **CIRCLE TO SEARCH**.
3. **Không cần cài Circlet, không cần Shizuku hay root.**

## Cài đặt

1. Tải APK của app này tại [**Releases**](../../releases/latest) (`Nút nổi Circlet` — file `.apk`).
2. Mở app **Nút nổi Circlet** → bấm **Bật nút nổi**.
3. Khi Android mở trang cài đặt, bật **Hiển thị trên ứng dụng khác** cho *Nút nổi Circlet* (nếu được hỏi quyền thông báo thì cho phép).
4. Quay lại app — nút tròn 4 màu sẽ xuất hiện ở mép phải màn hình.

> Trong app có nút **Mở Circle to Search ngay** và (nếu Google chưa phải trợ lý mặc định) nút **Đặt Google làm trợ lý**.

### Bật quyền Trợ năng cho tính năng Dịch màn hình (tùy chọn)

Tính năng **Dịch màn hình** cần một accessibility service của app để bấm nút **Dịch** trong Circle to Search thay bạn:

1. Trong app, bấm **Dịch màn hình ngay** → chọn **Cài đặt ứng dụng** → bấm **⋮ (3 chấm)** → **Cho phép cài đặt bị hạn chế** (Android 13+ hỏi bước này với app cài từ APK).
2. Quay lại app → bấm **Dịch màn hình ngay** → chọn **Trợ năng** → **Ứng dụng đã tải xuống** → bật **Dịch màn hình · Nút nổi Circlet**.
3. Quay lại app: mục **DỊCH MÀN HÌNH** sẽ hiện **Đã bật**.

App chỉ dùng quyền này khi bạn bấm dịch: tìm nút **Dịch** trong cửa sổ của Google rồi bấm vào đó, không đọc, không lưu và không gửi nội dung màn hình đi đâu (app không có quyền Internet).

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
- Nếu bấm nút mà không có gì xảy ra: kiểm tra Google còn là trợ lý mặc định và Circle to Search đang hoạt động (thử giữ nút Home hoặc bấm "Mở Circle to Search ngay" trong app).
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
- Vị trí nút được lưu trong `SharedPreferences` (`float_prefs`).
- `BootReceiver` khôi phục nút sau `BOOT_COMPLETED`.

## Cấu trúc mã nguồn

```
AndroidManifest.xml
app.properties                      versionCode, versionName, minSdk
res/
  values/colors.xml
  values/strings.xml                mô tả quyền Trợ năng
  xml/accessibility_service_config.xml
  drawable/ic_launcher_foreground.xml
  drawable/ic_tile_circle.xml       biểu tượng ô Quick Settings
  mipmap-anydpi-v26/ic_launcher.xml
java/com/bkggds/circlefloat/
  MainActivity.java                 giao diện điều khiển + menu sidebar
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
- [HiddenApiBypass](https://github.com/LSPosed/HiddenApiBypass) — © LSPosed, Apache-2.0 (đi kèm trong `libs/hiddenapibypass.jar`).
- **Circlet** — © ankitchanki, giấy phép GPL-3.0, forked từ [parallelcc/MiCTS](https://github.com/parallelcc/micts): https://github.com/ankitchanki/CTS
- Circle to Search và các nhãn hiệu Google thuộc về Google LLC. Dự án không liên kết với Google hay tác giả Circlet.
