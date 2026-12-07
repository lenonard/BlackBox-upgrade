# Rà soát tương thích Android 11–16 — giai đoạn 1

## Phạm vi
Đọc tĩnh các lớp khởi tạo, hook, quản lý User/process, giao diện trang User, cấu hình Gradle và hai module native. Chưa build APK, chưa thử trên thiết bị; không có GitHub Actions. Nhánh này không xác nhận hỗ trợ Android 13–16.

## Thay đổi
- Phân biệt ID User với vị trí trang; dùng stable ID cho ViewPager, sắp xếp danh sách User, mở đúng trang khi cài APK và chọn User khi cấu hình vị trí.
- Từ chối tái gán process đã được bind cho User/process khác. Không thay đổi cấu trúc Parcel BUserInfo cũ.
- Hồ sơ nhận dạng thử nghiệm: mỗi User đã tồn tại có thể đặt một package kiểm thử và giá trị IMEI (15 chữ số), serial (tối đa 64 ký tự). Lưu qua Binder trong tệp AtomicFile riêng, cache phía server; xóa khi xóa User. Chỉ các hook IMEI/serial đã xác định đọc fixture khi package khớp. Không thay đổi modem, không đọc IMEI thật; không có hồ sơ trả null/UNKNOWN. Không hỗ trợ Android ID, IMSI, MAC, fingerprint hay IMEI riêng từng SIM. Các API này vốn có giới hạn của Android, không cam kết mọi app nhìn thấy fixture. Dùng với app kiểm thử do mình sở hữu hoặc có quyền kiểm thử. Các User BlackBox không phải ranh giới bảo mật hệ điều hành.
- Không thu logcat tự động vào Downloads; giảm log debug Pine (giữ mode debuggable gốc để tránh thay đổi ART chưa được kiểm thử).
- Dùng Application.getProcessName trên API 28+, xử lý Binder null/chết và lỗi proxy rõ hơn.
- Daemon tùy chọn không làm crash khởi tạo nếu bị từ chối; thông báo foreground có icon và nội dung, không gọi inner service để hủy thông báo.
- Nhận biết API 32–36; khai báo exported rõ cho hai activity demo đang có intent filter.
- Thêm linker flag max-page-size=16384 cho libblackbox và libpine ARM64. Đây chỉ là căn chỉnh ELF; phải kiểm tra toàn bộ .so, zip alignment, NDK/AGP và code xử lý page size trước khi xác nhận tương thích 16 KB.

## Ma trận kiểm thử thủ công
| Android | API | Điểm kiểm tra |
| --- | --- | --- |
| 11 | 30 | Baseline, APK import, file redirect, nhiều User |
| 12 / 12L | 31/32 | ActivityTaskManager, exported, PendingIntent, foreground service |
| 13 | 33 | Thông báo, receiver, permission, ART |
| 14 | 34 | Receiver/export, foreground service type khi tăng target SDK, ART/hidden interface |
| 15 | 35 | Thiết bị ARM64 4 KB và 16 KB; ART, lifecycle |
| 16 | 36 | ART, Binder signature, native hook, job quota, page size |

Mọi hàng chưa kiểm thử. Duy trì targetSdk 30 hiện có trong giai đoạn baseline; chạy trên OS mới không tương đương target API mới. Không tăng target SDK hàng loạt khi chưa sửa các API liên quan.

### Regression checklist
1. Build demo ARM32/ARM64 bằng toolchain cũ tương thích, không thay đổi nhiều dependencies cùng lúc. Không coi x86 là được hỗ trợ chỉ vì Bcore khai báo ABI.
2. Cài cùng APK kiểm thử vào ít nhất hai User, đặt dữ liệu khác nhau. Tạo khoảng trống ID trong danh sách bằng thao tác test phù hợp; kiểm tra import và mở đúng User, kể cả xoay màn hình.
3. Đặt hai fixture IMEI/serial khác nhau cho cùng package kiểm thử. Khởi động lại app; xác minh API phù hợp, lưu qua restart, package khác không nhận fixture, xóa hồ sơ và xóa User. Không nhập định danh thiết bị thật.
4. Kiểm tra khi server bị kill rồi tái tạo, proxy thiếu service, daemon được bật/tắt; ghi log thủ công.
5. Đo PSS (dumpsys meminfo), CPU, thời gian cold/warm launch, so sánh master với nhánh này cùng thiết bị/APK.
6. Kiểm tra ELF alignment và APK packaging trên môi trường 16 KB. Kiểm tra Pine/ART theo phiên bản và cập nhật dependency theo từng bước.

## Rủi ro và công việc còn lại
- Gradle 6.5 / AGP 4.0.1 / Kotlin 1.4.31, JCenter và JitPack; chưa kiểm tra dependency có tải được.
- Pine dùng symbol/offset ART nội bộ; không suy diễn tương thích chỉ bằng SDK int. Phải đối chiếu upstream và test từng API/ART update.
- Các Binder proxy cũ cần kiểm tra từng method signature. Cần rà soát quyền, provider, PendingIntent, receiver, split APK, ABI và file redirect.
- Chưa audit đầy đủ lock ordering giữa PackageManager và UserManager, hay mô hình bảo mật Binder. Không dùng với dữ liệu quan trọng.
- Chưa đo hiệu năng và chưa xác minh giấy phép từng dependency.

Tham khảo:
- https://developer.android.com/about/versions/12/behavior-changes-12
- https://developer.android.com/about/versions/14/behavior-changes-14
- https://developer.android.com/about/versions/15/behavior-changes-all
- https://developer.android.com/about/versions/16/behavior-changes-all
- https://developer.android.com/guide/practices/page-sizes
