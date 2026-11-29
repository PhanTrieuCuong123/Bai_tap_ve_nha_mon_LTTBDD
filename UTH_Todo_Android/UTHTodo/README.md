# UTH Todo

Project Android (Kotlin + Jetpack Compose, kiến trúc **MVVM**), hiện thực đầy đủ các flow trong slide bài tập về nhà:

- **BT 01** – Firebase Authentication: màn Đăng nhập (Email/Password + Google Sign-In + "Dùng thử không cần tài khoản"), báo lỗi khi đăng nhập sai, báo thành công + vào Trang chủ khi đăng nhập đúng, vào Hồ sơ cá nhân từ Trang chủ.
- **BT 02** – Tích hợp các dịch vụ Firebase: `Authentication` (đã dùng), cấu trúc sẵn sàng để gắn thêm `Cloud Messaging`, `Storage`, `Remote Config`...
- **Tuần 04** – Flow Trang chủ, Danh sách, Chi tiết (xem/sửa/xoá/thêm việc nhỏ) đều có UI + "API" (ở đây là repository dùng chung đóng vai trò mock API, dễ dàng thay bằng Firestore/REST thật).
- **Thực hành MVVM** – Màn Thông báo (`NotificationViewModel`) tự sinh thông báo (sắp đến hạn / quá hạn / làm tốt lắm / nhắc việc) từ danh sách công việc, có `emptyView` khi không có thông báo nào.
- **Màn thêm mới theo MVVM** – `AddTaskScreen` + `AddTaskViewModel`, giao tiếp qua `TaskRepository` (đóng vai trò API).

**Quan trọng:** đây là **MỘT ứng dụng Android duy nhất** – tất cả các màn hình nằm trong cùng 1 `NavHost` (xem `MainActivity.kt`) và dùng chung 2 "nguồn dữ liệu" (singleton):
- `data/repository/TaskRepository.kt` – danh sách công việc (dùng chung cho Trang chủ / Danh sách / Chi tiết / Thêm mới / Thông báo).
- `data/repository/AuthRepository.kt` – trạng thái đăng nhập Firebase (dùng chung cho Đăng nhập / Hồ sơ).

Vì vậy khi bạn thêm/sửa/tick xong một việc ở màn này, các màn khác tự cập nhật ngay (giống cách Prototype trong slide chia sẻ dữ liệu giữa các màn).

## Cấu trúc thư mục

```
app/src/main/java/com/uth/smarttasks/
 ├─ data/
 │   ├─ model/Task.kt                # Task, SubTask, Category, Priority, AppNotification
 │   └─ repository/
 │       ├─ TaskRepository.kt        # "API mock" dùng chung – nguồn sự thật duy nhất
 │       └─ AuthRepository.kt        # Bọc FirebaseAuth
 ├─ ui/
 │   ├─ theme/                       # Color, Theme, Typography
 │   ├─ navigation/Routes.kt         # Khai báo route
 │   ├─ components/                  # MainScaffold (bottom nav), TaskCard, CategoryChip
 │   └─ screens/
 │       ├─ login/        LoginScreen + AuthViewModel
 │       ├─ home/         HomeScreen + HomeViewModel
 │       ├─ list/         ListScreen + ListViewModel
 │       ├─ detail/       DetailScreen + DetailViewModel
 │       ├─ add/          AddTaskScreen + AddTaskViewModel
 │       ├─ notification/ NotificationScreen + NotificationViewModel
 │       └─ profile/      ProfileScreen + ProfileViewModel
 └─ MainActivity.kt                  # 1 NavHost duy nhất gắn kết toàn bộ app
```

## Cách chạy project

### 1. Mở project
Mở thư mục này bằng **Android Studio** (Koala/Jellyfish trở lên) → để Android Studio tự đồng bộ Gradle (nếu thiếu `gradlew`, Android Studio sẽ tự tạo khi bạn bấm "Sync Now" / "Try Again").

### 2. Tạo project Firebase và bật Authentication
1. Vào [Firebase Console](https://console.firebase.google.com) → **Add project**.
2. Add app → chọn **Android**, package name: `com.uth.smarttasks`.
3. Tải file **`google-services.json`** → **ghi đè** file placeholder đang có sẵn tại `app/google-services.json`.
4. Vào **Authentication → Sign-in method** → bật:
   - **Email/Password**
   - **Google** (Firebase sẽ tự tạo OAuth Client).
5. Sau khi bật Google, vào **Project settings → Your apps**, copy **Web client ID** (loại "Web application" / client type 3).
6. Dán Web client ID đó vào `app/src/main/res/values/strings.xml`, thay cho giá trị `REPLACE_WITH_YOUR_FIREBASE_WEB_CLIENT_ID` ở key `default_web_client_id`.
7. (Nếu test trên máy thật/release) nhớ thêm **SHA-1** của máy bạn vào Firebase Console → Project settings → Your apps → Add fingerprint, để Google Sign-In hoạt động.

### 3. Build & chạy
Chạy app trên emulator/thiết bị có Google Play Services. Flow test gợi ý:
1. Màn **Đăng nhập**: thử đăng nhập sai → thấy Snackbar báo lỗi; đăng ký tài khoản mới hoặc "Tiếp tục với Google" → thấy Snackbar báo thành công và tự chuyển sang **Trang chủ**.
2. Từ Trang chủ bấm vào avatar/Thông báo hoặc tab **Cài đặt** → xem **Hồ sơ cá nhân**.
3. Bấm nút **+** → **Thêm mới** một việc → Lưu → quay lại Trang chủ/Danh sách thấy việc mới xuất hiện ngay.
4. Bấm vào 1 việc ở Trang chủ/Danh sách → vào **Chi tiết**, tick việc nhỏ, đánh dấu hoàn thành, hoặc xoá việc.
5. Qua tab **Thông báo** → thấy các thông báo tự sinh theo hạn chót của công việc (sắp đến hạn / quá hạn / làm tốt lắm).

## Ghi chú / hướng mở rộng
- Đăng nhập bằng **Facebook** hoặc **Số điện thoại (OTP)**: đã chừa sẵn kiến trúc ở `AuthRepository` + `AuthViewModel`, chỉ cần thêm SDK tương ứng (Facebook SDK / `PhoneAuthProvider`) và 1-2 hàm `signInWithFacebook()` / `signInWithPhone()` theo đúng pattern đang có.
- Khi học tới Firestore/Realtime Database, chỉ cần thay nội dung bên trong `TaskRepository` (giữ nguyên chữ ký hàm `tasks`, `add`, `update`, `delete`, `setDone`...) — toàn bộ ViewModel/UI phía trên **không cần sửa gì**, đúng tinh thần MVVM.
- Nhớ thực hiện đúng yêu cầu của thầy/cô: **push code lên GitHub** sau khi chạy được.
