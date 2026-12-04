# Cách gắn vào repo Kittydy0Laucher

1. Chép `.github/workflows/build-kittydy0-apk.yml` vào `.github/workflows/` của repo.
   Push lên `main` là Actions tự build, APK nằm ở tab Actions > run > Artifacts.
   Push tag `v1.0.0` thì APK tự đăng lên Releases.
2. Chép thư mục `ui/` vào `ZalithLauncher/src/main/java/com/movtery/zalithlauncher/ui/kitty/`
   (đổi dòng `package` nếu đường dẫn của bạn khác).
3. Thêm ảnh nền và logo vào `res/drawable`, rồi gọi `KittyHomeScreen(...)` thay cho màn hình Home cũ.
4. Nếu thiếu icon, thêm `androidx.compose.material:material-icons-extended` vào `build.gradle.kts` của module app.

## Ký APK release (tùy chọn)
Vào Settings > Secrets and variables > Actions, thêm 4 secret:
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
Không có secret thì workflow vẫn build bản debug (tự ký bằng debug key, cài được ngay).
