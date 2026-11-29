# UTH SmartTasks (UTH Todo)
Link GitHub: https://github.com/PhanTrieuCuong123/Bai_tap_ve_nha_mon_LTTBDD/tree/main/UTH_Todo_Android

Ứng dụng quản lý công việc cho Android, viết bằng **Kotlin + Jetpack Compose**, theo kiến trúc **MVVM**. Dự án thực hiện các bài tập về nhà và thực hành môn Lập trình thiết bị di động (Firebase, MVVM, gọi API, bất đồng bộ).

Toàn bộ app là **một ứng dụng duy nhất**: một `NavHost` (`MainActivity.kt`) và hai nguồn dữ liệu dùng chung là `TaskRepository` và `AuthRepository`, nên thay đổi ở màn này sẽ cập nhật ngay ở các màn khác.

## Tính năng

| Bài | Nội dung | Vị trí trong code |
|---|---|---|
| BT về nhà 01 | Firebase Authentication: Email/Password, Google, dùng thử không cần tài khoản. Báo lỗi khi đăng nhập sai, báo thành công và vào Trang chủ khi đúng, vào Hồ sơ từ Trang chủ | `ui/screens/login`, `ui/screens/profile`, `data/repository/AuthRepository.kt` |
| BT về nhà 02 | Tích hợp Firebase: Authentication, Firestore, Storage, Cloud Messaging, Remote Config, Analytics, Crashlytics | `data/firebase/FirebaseServices.kt` |
| Tuần 04: Trang chủ | Thống kê tiến độ, nhóm Học tập / Cuộc sống, danh sách việc hôm nay (UI + API) | `ui/screens/home` |
| Tuần 04: Danh sách | Tìm kiếm, lọc theo nhóm, tách "Cần làm" và "Đã xong" (UI + API) | `ui/screens/list` |
| Tuần 04: Chi tiết | Xem, sửa, xóa việc, đánh dấu hoàn thành, quản lý việc nhỏ (UI + API) | `ui/screens/detail` |
| Tuần 04: Thêm mới | Thêm việc theo MVVM, giao tiếp API qua `TaskRepository` | `ui/screens/add` |
| Thực hành 1: MVVM | Màn Thông báo: ViewModel tạo danh sách, sau 10 giây danh sách rỗng thì hiện `emptyView` | `ui/screens/notification` |

## Công nghệ

- **Giao diện:** Jetpack Compose, Material 3, Navigation Compose, Coil
- **Kiến trúc:** MVVM, `ViewModel`, `StateFlow`
- **Bất đồng bộ:** Kotlin Coroutines, Flow
- **Mạng:** OkHttp (REST API)
- **Firebase:** Auth, Firestore, Storage, Cloud Messaging, Remote Config, Analytics, Crashlytics
- **Cấu hình:** `minSdk 26`, `targetSdk 34`, Java 17

## Cấu trúc thư mục

```
app/src/main/java/com/uth/smarttasks/
 ├─ MainActivity.kt                 # NavHost duy nhất của app
 ├─ UthApp.kt                       # Application: khởi tạo Firebase
 ├─ data/
 │   ├─ model/Task.kt               # Task, SubTask, Category, Priority, AppNotification
 │   ├─ remote/MockApi.kt           # Gọi REST API (GET / POST / PATCH / DELETE)
 │   ├─ repository/                 # TaskRepository, AuthRepository
 │   └─ firebase/                   # FirebaseServices, UthMessagingService
 └─ ui/
     ├─ theme/                      # Color, Theme
     ├─ navigation/Routes.kt        # Khai báo route
     ├─ components/                 # MainScaffold, TaskCard, LoadStateBanner, ...
     └─ screens/                    # login, home, list, detail, add, notification, profile
```

## Bất đồng bộ và đồng thời (Concurrency)

- **Coroutines và dispatcher:** các lệnh gọi mạng trong `MockApi` chạy bằng `withContext(Dispatchers.IO)`, không chặn luồng giao diện.
- **Scope riêng cho Repository:** `TaskRepository` dùng `CoroutineScope(SupervisorJob() + Dispatchers.IO)`, một tác vụ nền lỗi không làm hỏng tác vụ khác.
- **Luồng dữ liệu phản ứng:** danh sách việc và trạng thái tải (`Loading / Success / Error`) là `StateFlow`, màn hình tự vẽ lại khi dữ liệu đổi.
- **Optimistic update:** thêm, sửa, xóa việc được cập nhật local ngay, sau đó gửi API và đồng bộ Firestore ở nền.
- **An toàn khi nhiều luồng:** tập `dirty` (`ConcurrentHashMap.newKeySet()`) đánh dấu việc đã sửa local, để kết quả `GET` đến muộn không ghi đè thay đổi của người dùng.
- **Kết hợp nhiều luồng:** `NotificationViewModel` dùng `combine(...)` cùng `delay(10_000)` trong `viewModelScope` để chuyển sang trạng thái rỗng sau 10 giây.
- **Suspend cho Google Play Services:** dùng `kotlinx-coroutines-play-services` (`.await()`) cho Auth và Storage.

## Chạy project

1. Mở thư mục `UTHTodo` bằng Android Studio hoặc IntelliJ (có plugin Android), đặt **Gradle JDK = 17** và chờ Sync xong.
2. Đặt file `google-services.json` của project Firebase vào `app/`, package name là `com.uth.smarttasks`.
3. Trên Firebase Console bật: **Authentication** (Email/Password, Google, Anonymous), **Firestore**. Storage yêu cầu gói Blaze nên chức năng đổi ảnh đại diện chỉ chạy khi đã bật.
4. Dán **Web client ID** vào `app/src/main/res/values/strings.xml` ở khóa `default_web_client_id`. Chạy trên máy thật thì thêm SHA-1 vào Firebase.
5. Chọn thiết bị và bấm **Run**.