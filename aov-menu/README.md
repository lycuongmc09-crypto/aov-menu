# AOV Menu — UI Overlay Mẫu (Giả lập)

Bản demo **chỉ UI + trạng thái giả lập**. Không đọc/ghi bộ nhớ game, không inject vào tiến trình Liên Quân Mobile thật, không bypass anti-cheat/ACE.

## Chạy web demo (xem ngay)
Mở trực tiếp `index.html` bằng trình duyệt, hoặc:

```powershell
cd aov-menu
python -m http.server 8000
# mở http://localhost:8000
```

- Nút tròn **AOV**: mở/đóng menu, kéo để di chuyển.
- Kéo thanh tiêu đề menu để di chuyển menu.
- Toggle: ESP Box/Line/Health/Name, Aimbot, Map Hack, Skin Changer, Speed, No Cooldown — đều là UI state, ESP preview vẽ trên canvas giả lập.
- Slider FOV / Smooth, đổi màu chủ đề, chỉnh độ mờ menu.
- Save/Load/Reset config: web dùng `localStorage` (tương đương `SharedPreferences` ở Android), tự lưu mỗi khi đổi.

## Android source skeleton
Thư mục `android/` là project Android tối giản (Java thuần, không cần thư viện ngoài):

- `MainActivity.java` — xin quyền `SYSTEM_ALERT_WINDOW`, bật/dừng `OverlayService`, đọc/ghi `SharedPreferences`.
- `OverlayService.java` — tạo cửa sổ nổi bằng `WindowManager` (kiểu overlay thông thường), nút floating mở menu, menu có toggle + slider FOV/Smooth + lưu cấu hình. Toàn bộ chỉ thao tác UI của chính app.

Build: mở thư mục `android/` bằng Android Studio → Run, hoặc:

```powershell
cd android
.\gradlew.bat assembleDebug
```

Cài APK rồi mở app **AOV Menu** → bấm **"1. Cấp quyền hiển thị trên màn hình"** (hệ thống mở Settings, bật quyền cho app) → quay lại app, trạng thái chuyển xanh → bấm **"2. Bắt đầu Overlay"**. Nút tròn **AOV** nổi trên màn hình: kéo để di chuyển (vị trí được nhớ), chạm để mở menu. Menu gồm header kéo được + nút đóng, ESP preview vẽ theo toggle thật, các toggle ESP/Aimbot/Map/Skin/Speed/NoCD, slider FOV 10–300 / Smooth 1–100 / độ mờ, chọn màu chủ đạo, nút Save/Load/Reset (lưu `SharedPreferences`, mở lại app vẫn giữ cấu hình). Dừng bằng nút **Dừng Overlay**, nút **Mở lại menu**, hoặc bấm vào notification **"AOV Menu đang chạy"**. Đây là overlay UI độc lập của app mẫu, không gắn vào tiến trình game.

> Lưu ý Android 14+: service chạy dạng foreground `specialUse`, có notification — nếu không thấy nút nổi, kiểm tra lại quyền overlay và notification của app.

## Build APK bằng GitHub Actions (workflow `Build AOV Menu APK`)

Workflow nằm ở `.github/workflows/build-aov-apk.yml` tại **root của repo**
(bản sao tham khảo trong `aov-menu/.github/workflows/` — GitHub chỉ chạy bản ở root).
Workflow chạy khi `push` thay đổi trong `aov-menu/**`, hoặc bấm **Run workflow** thủ công.
CI dùng: JDK 17 Temurin → Android SDK 34 → Gradle 8.7 (tự sinh `gradlew` nếu thiếu) →
`./gradlew assembleDebug` trong `aov-menu/android` → upload artifact APK.

Thư mục hiện tại **chưa phải git repo GitHub**. Các bước cần làm một lần:

```powershell
# 1) Tạo repo rỗng trên github.com (đừng tick README), rồi ở root project:
git init
git add .
git commit -m "AOV menu UI demo + GitHub Actions build APK"
git branch -M main
git remote add origin https://github.com/<user>/<repo>.git
git push -u origin main
```

2) Vào tab **Actions** → chọn workflow **Build AOV Menu APK** → đợi xanh →
mục **Artifacts: `aov-menu-debug-apk`** → tải về, giải nén lấy `app-debug.apk`, cài lên điện thoại.

## Cấu trúc
```
aov-menu/
├── index.html          # web demo chạy ngay
├── README.md
└── android/
    ├── build.gradle
    ├── settings.gradle
    ├── app/build.gradle
    └── app/src/main/
        ├── AndroidManifest.xml
        └── java/com/example/aovmenu/
            ├── MainActivity.java
            └── OverlayService.java
```
