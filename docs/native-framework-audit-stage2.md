# Giai đoạn 2 — Pine, NativeCore, Android Framework Proxy

## Thay đổi
- Pine legacy: từ chối khởi tạo API 33+; bỏ tải module Xposed trên API 33+ cho tới khi có implementation được kiểm thử. Không phải hỗ trợ Pine mới.
- NativeCore: kiểm tra JNIEnv và RegisterNatives, sao chép chuỗi IO rồi giải phóng JNI UTF chars, bảo vệ danh sách rule bằng mutex.
- JniHook: giới hạn vòng đọc cấu trúc ART theo số phần tử, từ chối layout không nhận diện, global reference cho MethodUtils. Giới hạn kích thước là kiểm tra phòng vệ, không chứng minh offset đúng.
- UnixFileSystem: sửa chữ ký JNI setLastModifiedTime0/getSpace0.
- BActivityThread: kiểm tra package/context, truyền exception từ main thread cho caller, timeout 30s (tác vụ đã bắt đầu có thể vẫn tiếp tục; cần restart process khi binding hỏng).
- HCallbackProxy: null-check danh sách transaction cũ, nhận diện item theo type, phát hiện callback bị gỡ.
- ActivityTaskManager: tìm TaskDescription theo kiểu thay vì index cố định.
- HookManager: ghi lỗi LinkageError trong quá trình inject.

## Chưa giải quyết
- Chưa build hoặc chạy APK; chưa đo hiệu năng. Tất cả thay đổi cần regression test.
- ART trên API 33–36 chưa xác minh, kể cả NativeCore độc lập Pine. Dò layout không bảo đảm đúng cấu trúc; không coi đây là bản tương thích Android 16.
- Chưa port transaction model mới của Android 15/16, PermissionManager/AttributionSource, các API ẩn, hay đầy đủ JNI signature. Thiếu service có thể làm app không khởi chạy.
- Chưa xác minh toàn bộ caller và ownership của overload IO::redirectPath(const char*); vẫn còn nguy cơ leak.
- Chưa thay Pine upstream, chưa hoàn thiện 16 KB packaging / native dependencies.
- Không chạy GitHub Actions.

## Kiểm thử thủ công
1. Build ARM64 và lấy log build đầy đủ.
2. Ghi API, ABI, page size và phiên bản ART APEX.
3. Chạy demo, import APK kiểm thử, thử 2 User, launch/stop/relaunch, WebView, file IO và foreground/background.
4. Thu logcat crash, stack trace Java hoặc native tombstone (ẩn thông tin cá nhân trước khi chia sẻ).
5. So sánh API 30/31 với 33/34/35/36; không bật Pine legacy trên API 33+.
6. Xác minh APK native alignment bằng công cụ SDK/NDK và thiết bị 16 KB.

## Tham khảo
- https://github.com/canyie/pine
- https://developer.android.com/about/versions/16/behavior-changes-all
- https://developer.android.com/guide/practices/page-sizes
