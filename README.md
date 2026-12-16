# Nút nổi Circlet · Circlet Floating Button

<p align="center">
  <img src="docs/logo.svg" width="120" alt="Nút nổi Circlet" />
</p>

<p align="center">
  <b>Nút nổi trên màn hình để mở nhanh Circle to Search qua Circlet</b><br/>
  Android 8.0+ · Không cần root · Không có quyền Internet · Không thu thập dữ liệu
</p>

Đây là **app đồng hành** cho [Circlet](https://github.com/ankitchanki/CTS) của tác giả **ankitchanki** — app mã nguồn mở giúp mở Circle to Search kiểu Pixel trên Android 9–16 bằng Shizuku. App này vẽ một nút nổi tròn 4 màu luôn nằm trên màn hình; **chạm vào là Circlet mở Circle to Search ngay**, không cần tìm icon hay kéo Quick Settings.

> App này **không phải bản mod của Circlet**, không chứa mã nguồn Circlet và không thay thế Circlet. Nó chỉ gọi `MainActivity` công khai của Circlet khi bạn chạm nút.

---

## Tính năng

- 🔵 **Nút nổi 4 màu** luôn trên các ứng dụng khác, chạm là mở Circle to Search.
- ✋ **Kéo để di chuyển**, thả gần mép trái/phải để **bám cạnh**; vị trí được ghi nhớ giữa các lần dùng.
- 📳 **Rung nhẹ** khi chạm nút.
- 🔁 **Tự bật lại sau khi khởi động lại máy** nếu bạn đã bật trước đó.
- 🔔 **Tắt nhanh** từ thông báo hoặc từ nút trong app.
- 🎨 **Giao diện tối** với thẻ trạng thái, trạng thái Circlet (đã cài/chưa cài, phiên bản), nút mở Circle to Search ngay và nút tải Circlet từ GitHub của tác giả.
- 🪶 **Nhẹ**: plain Java, không AndroidX/Kotlin, không quảng cáo, không analytics, không quyền Internet.

## Yêu cầu

1. **Android 8.0+ (API 26+)**.
2. **Circlet** (bắt buộc, để mở Circle to Search): tải bản chính thức từ GitHub của tác giả:
   - 👉 [**Tải Circlet mới nhất (GitHub ankitchanki/CTS)**](https://github.com/ankitchanki/CTS/releases/latest)
   - Chọn **`Circlet-Full_…apk`** (có Shizuku, hiệu ứng thu nhỏ màn hình, tiện ích một chạm) hoặc **`Circlet-Lite_…apk`** (nhẹ, không cần Shizuku).
   - Đã thử với **Circlet v1.7.0** (versionCode 88).
3. Circle to Search phải hoạt động khi bạn bấm icon Circlet (Google app đã cập nhật và đặt làm assistant mặc định; xem hướng dẫn chi tiết trong README của Circlet).

## Cài đặt

1. Cài **Circlet** từ [GitHub của tác giả](https://github.com/ankitchanki/CTS/releases/latest) và mở Circlet một lần để chắc chắn Circle to Search hoạt động.
2. Tải APK của app này tại [**Releases**](../../releases/latest) (`Nút nổi Circlet` — file `.apk`).
3. Mở app **Nút nổi Circlet** → bấm **Bật nút nổi**.
4. Khi Android mở trang cài đặt, bật **Hiển thị trên ứng dụng khác** cho *Nút nổi Circlet* (nếu được hỏi quyền thông báo thì cho phép).
5. Quay lại app — nút tròn 4 màu sẽ xuất hiện ở mép phải màn hình.

> Trong app cũng có nút **Tải Circlet từ GitHub** và **Mở Circle to Search ngay** (khi Circlet đã được cài).

## Hướng dẫn sử dụng

| Thao tác | Kết quả |
| --- | --- |
| **Chạm** nút tròn 4 màu | Mở Circle to Search (gọi Circlet → Google) |
| **Giữ & kéo** nút | Di chuyển nút đến bất kỳ đâu |
| **Thả gần mép trái/phải** | Nút bám cạnh trái/phải, lưu vị trí |
| **Tắt** trong app | Mở app → bấm **Tắt nút nổi** |
| **Tắt** từ thông báo | Kéo thông báo → bấm **Tắt nút nổi** |
| Khởi động lại máy | Nút tự bật lại nếu trước đó đang bật |

**Mẹo:**

- Muốn nút không che nội dung: kéo nút lên gần cạnh trên hoặc xuống thấp, hoặc bám cạnh trái/phải.
- Nếu bấm nút mà không có gì xảy ra: kiểm tra Circlet còn cài và bấm icon Circlet xem Circle to Search có mở không. Trạng thái Circlet được hiển thị ngay trong app.
- Trên Xiaomi/HyperOS, nếu nút bị hệ thống tắt nền: mở *Cài đặt → Ứng dụng → Nút nổi Circlet* và bật **Tự khởi động** + chọn tiết kiệm pin **Không hạn chế**.

## Quyền và quyền riêng tư

| Quyền | Dùng để |
| --- | --- |
| `SYSTEM_ALERT_WINDOW` | Hiển thị nút nổi trên các ứng dụng khác |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Giữ nút nổi luôn hoạt động (có thông báo) |
| `POST_NOTIFICATIONS` | Hiện thông báo điều khiển nút nổi |
| `RECEIVE_BOOT_COMPLETED` | Tự bật lại nút sau khi khởi động lại máy |
| `VIBRATE` | Rung nhẹ khi chạm nút |

- **Không có quyền `INTERNET`** → app không thể gửi dữ liệu đi đâu, không quảng cáo, không theo dõi.
- Không cần root, không dùng Shizuku trực tiếp (Shizuku chỉ là tính năng tùy chọn của Circlet).
- Khi chạm nút, app chỉ mở `io.github.ankitchanki.circlet.ui.activity.MainActivity` (activity công khai của Circlet).

## Cách hoạt động

- `FloatingService` là foreground service loại `specialUse`, thêm `BubbleView` vào `WindowManager` với `TYPE_APPLICATION_OVERLAY`.
- `BubbleView` tự vẽ hình tròn trắng và vòng 4 màu kiểu Google bằng `Canvas`.
- Chạm nút → gửi intent tới `MainActivity` của Circlet (fallback sang launch intent của package nếu cần).
- Vị trí nút được lưu trong `SharedPreferences` (`float_prefs`).
- `BootReceiver` khôi phục nút sau `BOOT_COMPLETED`.

## Cấu trúc mã nguồn

```
AndroidManifest.xml
app.properties                      versionCode, versionName, minSdk
res/
  values/colors.xml
  drawable/ic_launcher_foreground.xml
  mipmap-anydpi-v26/ic_launcher.xml
java/com/buddyapps/circletfloat/
  MainActivity.java                 giao diện điều khiển
  FloatingService.java              service nút nổi
  BubbleView.java                   vẽ nút nổi 4 màu
  BootReceiver.java                 tự bật sau reboot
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

Script sẽ tự tạo keystore ở `keys/` nếu chưa có. Mỗi lần phát hành bản mới, tăng `versionCode` và `versionName` trong `app.properties`.

## Giấy phép và ghi công

- Mã nguồn app này: [MIT License](LICENSE).
- **Circlet** — © ankitchanki, giấy phép GPL-3.0, forked từ [parallelcc/MiCTS](https://github.com/parallelcc/micts): https://github.com/ankitchanki/CTS
- Circle to Search và các nhãn hiệu Google thuộc về Google LLC. Dự án không liên kết với Google hay tác giả Circlet.
