![BlackBox](assets/banner.png)

# BlackBox-upgrade — Engine ảo hóa ứng dụng Android

[English (tài liệu gốc)](README_EN.md) · [BlackBox gốc](https://github.com/FBlackBox/BlackBox) · [Giấy phép](LICENSE)

![Android](https://img.shields.io/badge/platform-Android-green.svg)
![Phiên bản nền](https://img.shields.io/badge/base-2.1.0-blue.svg)
![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)

> The only people who have anything to fear from free software are those whose products are worth even less.
>
> — David Emery

## Giới thiệu

BlackBox là engine ảo hóa ứng dụng dành cho Android, cho phép cài đặt APK vào môi trường ảo, khởi chạy và nhân bản ứng dụng mà không cần cài từng APK vào hệ điều hành theo cơ chế thông thường. Engine quản lý các ứng dụng và người dùng ảo thông qua lớp API của BlackBox.

BlackBox-upgrade được xây dựng trên mã nguồn BlackBox 2.1.0 nhằm bảo tồn, kiểm tra và tiếp tục phát triển dự án. Ưu tiên hiện tại là khôi phục khả năng biên dịch, đánh giá độ ổn định, kiểm tra các phụ thuộc và khả năng tương thích Android trước khi mở rộng tính năng.

## Khả năng hỗ trợ

Theo tài liệu của dự án gốc, BlackBox hỗ trợ Android 5.0–12.0 và không hỗ trợ Android 4.x. Đây là phạm vi tương thích được công bố trước đây, chưa được kiểm chứng lại trên kho mã nguồn này.

Tài liệu gốc đề cập việc đặt `targetSdkVersion` ở mức 28 hoặc thấp hơn có thể cải thiện khả năng tương thích trong một số môi trường thử nghiệm. Cấu hình Gradle hiện tại đặt giá trị này là 30. Không nên tự động hạ phiên bản SDK mục tiêu nếu chưa đánh giá tác động về bảo mật và tương thích.

> **Lưu ý:** Độ ổn định chưa được kiểm thử rộng rãi. Chỉ sử dụng với ứng dụng và dữ liệu mà bạn có quyền thử nghiệm. Môi trường ảo hóa ứng dụng không mặc nhiên là ranh giới bảo mật độc lập.

## Phiên bản phát hành

- [Các bản phát hành của BlackBox gốc](https://github.com/FBlackBox/BlackBox/releases).
- [Các bản build thử nghiệm lịch sử của AutoBlackBox](https://github.com/AutoBlackBox/BlackBox/tags).
- [Các bản phát hành của BlackBox-upgrade](https://github.com/lenonard/BlackBox-upgrade/releases).

Hai liên kết đầu là nguồn tham khảo lịch sử, không phải bản phát hành đã được xác minh của BlackBox-upgrade.

## Kiến trúc và cấu trúc dự án

Ứng dụng demo gốc có các biến thể riêng cho ARM 32-bit và ARM 64-bit, bao gồm bản thường và bản Beta. Nếu ứng dụng cần chạy không xuất hiện trong danh sách, hãy kiểm tra kiến trúc ABI và sử dụng bản demo tương ứng.

| Thành phần | Vai trò |
| --- | --- |
| `app/` | Giao diện và các thao tác của người dùng trên Android |
| `Bcore/` | Engine ảo hóa cốt lõi và điều phối ứng dụng |
| `Bcore/black-fake/` | Module hỗ trợ lớp ảo hóa |
| `Bcore/black-hook/` | Module hook |
| `Bcore/pine-core/`, `Bcore/pine-xposed/`, `Bcore/pine-xposed-res/` | Các module tích hợp Pine và Xposed |
| `android-mirror/` | Lớp truy cập các thành phần Android Framework |
| `assets/` | Hình ảnh và tài nguyên tài liệu |
| `gradle/` | Gradle Wrapper |

Cấu hình hiện tại của Bcore khai báo ABI `armeabi-v7a`, `arm64-v8a` và `x86`; các biến thể demo chỉ khai báo ARM. Việc khai báo ABI không đồng nghĩa với việc đã xác minh khả năng chạy trên kiến trúc đó.

## Biên dịch trên Windows

Nhánh nâng cấp sử dụng Gradle 8.9, AGP 8.7.2 và Kotlin 2.1.21. Khuyến nghị Gradle JDK 17; JDK 21 cũng được Gradle 8.9 hỗ trợ. Java/Kotlin vẫn sinh bytecode 1.8, Kotlin language/API 1.9. Không tự động nâng AGP hoặc Gradle khi Android Studio đề nghị.

Trong Android Studio > SDK Manager, cài:
- Android SDK Platform 30.
- Android SDK Build-Tools 34.0.0.
- Android SDK Platform-Tools.
- NDK (Side by side) 21.4.7075529.
- CMake 3.10.2 (SDK package 3.10.2.4988404).

Trong Settings > Build, Execution, Deployment > Build Tools > Gradle, chọn Gradle Wrapper và JDK 17 (hoặc 21). Mở thư mục chứa settings.gradle; Android Studio sẽ tạo local.properties theo đường dẫn SDK của máy.

```powershell
git clone -b upgrade/android-11-16-foundation https://github.com/lenonard/BlackBox-upgrade.git
cd BlackBox-upgrade
.\gradlew.bat --version
.\gradlew.bat help --stacktrace
.\build-local.bat 64
```

Chạy `.\build-local.bat 32` để build ARM32, hoặc `.\build-local.bat both` để build cả hai. APK debug nằm trong `app/build/outputs/apk/`. Khi dùng terminal, JAVA_HOME phải trỏ đến JDK 17 hoặc 21; thiết lập Gradle JDK trong Android Studio không tự thay đổi JAVA_HOME của terminal.

Nếu đang dùng bản clone cũ, nên lấy bản clone sạch hoặc cập nhật nhánh rồi đóng IDE và xóa cache .gradle của riêng dự án nếu cần (không xóa cache Gradle toàn hệ thống). Dùng Gradle Wrapper thay vì lệnh gradle cài sẵn. Các phiên bản SDK, NDK và CMake được cố định để hạn chế sai khác giữa máy. Không commit local.properties hay khóa ký.

Workflow GitHub Actions build APK đã được gỡ khỏi nhánh này theo yêu cầu chuyển sang build local. Build trước đó đã thành công với toolchain cũ, nhưng cấu hình mới chưa được biên dịch hoặc kiểm thử trên Windows. Đây là migration build, không chứng minh APK chạy trên Android 11–16.

## Hướng dẫn sử dụng API

### Bước 1: Khởi tạo BlackBox

Thêm đoạn mã sau vào lớp `Application` của ứng dụng host:

```java
@Override
protected void attachBaseContext(Context base) {
    super.attachBaseContext(base);
    try {
        BlackBoxCore.get().doAttachBaseContext(base, new ClientConfiguration() {
            @Override
            public String getHostPackageName() {
                return base.getPackageName();
            }
        });
    } catch (Exception e) {
        e.printStackTrace();
    }
}

@Override
public void onCreate() {
    super.onCreate();
    BlackBoxCore.get().doCreate();
}
```

### Bước 2: Cài ứng dụng vào BlackBox

```java
// Với ứng dụng đã được cài trên thiết bị, cung cấp tên package.
BlackBoxCore.get().installPackageAsUser("com.tencent.mm", userId);

// Với tệp APK chưa được cài, cung cấp đường dẫn tệp.
BlackBoxCore.get().installPackageAsUser(
    new File("/sdcard/com.tencent.mm.apk"), userId
);
```

`userId` là ID người dùng ảo tương ứng trong BlackBox. Cần bảo đảm tệp APK có thể được ứng dụng host truy cập.

### Bước 3: Khởi chạy ứng dụng

```java
BlackBoxCore.get().launchApk("com.tencent.mm", userId);
```

### Nhân bản ứng dụng

<img src="assets/multiw.gif" width="50%" alt="Minh họa nhân bản ứng dụng trong BlackBox">

### Lấy danh sách ứng dụng đã cài trong BlackBox

```java
// flags sử dụng theo quy ước API Android tương ứng.
BlackBoxCore.get().getInstalledApplications(flags, userId);
BlackBoxCore.get().getInstalledPackages(flags, userId);
```

### Lấy thông tin người dùng ảo

```java
List<BUserInfo> users = BlackBoxCore.get().getUsers();
```

Tham khảo lớp `BlackBoxCore` trong mã nguồn để tìm hiểu thêm các API. Các ví dụ được giữ lại từ tài liệu dự án gốc và cần kiểm tra thực tế trên môi trường build hiện tại.

### Xposed

Mã nguồn gốc tích hợp hỗ trợ module Xposed thông qua các thành phần Pine. Khả năng tương thích và độ ổn định của tính năng này cần được kiểm thử lại.

## Kế hoạch bảo trì và phát triển

- [ ] Kiểm tra toàn bộ cấu trúc và tính đầy đủ của mã nguồn.
- [ ] Khôi phục khả năng phân giải các thư viện phụ thuộc.
- [ ] Xác định phiên bản JDK, SDK, NDK và CMake phù hợp.
- [ ] Biên dịch thành công các bản APK demo 32-bit và 64-bit.
- [ ] Kiểm thử khởi tạo, cài đặt, khởi chạy và nhân bản ứng dụng.
- [ ] Đánh giá lỗi runtime, độ ổn định, hiệu năng và khả năng tương thích Android.
- [ ] Rà soát giấy phép và nguồn gốc các thành phần bên thứ ba.
- [ ] Bổ sung kiểm thử và tự động hóa build khi môi trường đã ổn định.

Các mục trên là kế hoạch, không phải tính năng đã hoàn thành.

## Đóng góp

Mọi đóng góp thông qua Pull Request đều được hoan nghênh.

- Mô tả rõ vấn đề, nguyên nhân và nội dung thay đổi.
- Tuân thủ phong cách mã nguồn và kiến trúc hiện tại.
- Với sửa lỗi, cung cấp thông tin môi trường và bước tái hiện nếu có.
- Không đưa khóa API, thông tin xác thực hoặc dữ liệu cá nhân vào kho mã nguồn.

## Ghi nhận

Dự án kế thừa công sức của các tác giả BlackBox và các dự án được ghi nhận trong tài liệu gốc:

- [FBlackBox/BlackBox](https://github.com/FBlackBox/BlackBox)
- [VirtualApp](https://github.com/asLody/VirtualApp)
- [VirtualAPK](https://github.com/didi/VirtualAPK)
- [BlackReflection](https://github.com/CodingGay/BlackReflection)
- [FreeReflection](https://github.com/tiann/FreeReflection)
- [Pine](https://github.com/canyie/pine)

Thông tin tài trợ lịch sử của tác giả gốc được giữ trong [README_EN.md](README_EN.md).

## Giấy phép

Kho mã nguồn hiện có tệp [LICENSE](LICENSE) theo Apache License 2.0. Thông báo bản quyền của dự án gốc được giữ nguyên bên dưới. Giấy phép và nguồn gốc của từng thành phần bên thứ ba cần được rà soát riêng trước khi phân phối lại.

```
Copyright 2022 BlackBox

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

   http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
