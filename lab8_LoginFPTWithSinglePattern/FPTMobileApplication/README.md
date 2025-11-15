1. Hướng dẫn cài đặt môi trường
- Xử dụng xampp, cài đặt môi trường
- Ở XAMPP Control Panel, khởi động Apache và MySQL
- Tạo file login_signup_api.php trong thư mục C:\xampp\htdocs\

2. Cách cấu hình database
- Tạo user account với username: user_mobile1, password: 123456789
- Tạo database tên "fpt_mobile_demo"
- Tạo table tên "kh_tbl"
  Query:
  CREATE TABLE kh_tbl (
  id INT AUTO_INCREMENT PRIMARY KEY,
  acc_kh VARCHAR(50) NOT NULL UNIQUE,
  pass_kh VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
  );

3. Chạy ứng dụng
- Run project trong Android Studio
- Chạy ứng dụng trên thiết bị thật hoặc giả lập
- Đăng ký tài khoản mới hoặc đăng nhập với tài khoản đã có
- Kiểm tra chức năng đăng ký và đăng nhập
- Đăng nhập thành công
- kiểm tra chức năng quyền camera và quyền thư viện ảnh

4. Các vấn đề thường gặp và cách khắc phục
- Lỗi kết nối các permisstion trong AndroidManifest.xml
- Thêm các uses-permission cần thiết:
  <uses-permission android:name="android.permission.INTERNET" />
  <uses-permission android:name="android.permission.CAMERA" />
  <uses-feature android:name="android.hardware.camera" android:required="false" />
  <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
  <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
- Trong manifest, thay đổi activity chính thành LoginActivity:
  <activity android:name=".LoginActivity">
  <intent-filter>
  <action android:name="android.intent.action.MAIN" />
  <category android:name="android.intent.category.LAUNCHER" />
  </intent-filter>
  </activity>
- Trong manifest, thêm các activity cần thiết:
  <activity android:name=".SignupActivity" />
  <activity android:name=".WelcomeActivity" />
- trong build.gradle (FptMoblieApplication) thêm các dependencies cần thiết:
  implementation("com.squareup.retrofit2:retrofit:2.9.0")
  implementation("com.squareup.retrofit2:converter-gson:2.9.0")
- sử dụng url: http://10.0.2.2/