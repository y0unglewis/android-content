# Android Content – Photo Viewer

Bài thực hành Content Provider: đọc thư viện ảnh cục bộ bằng MediaStore, ContentResolver và Cursor.

## Chạy ứng dụng

- Android Studio, JDK 17, Android SDK 35; thiết bị/emulator Android 10 (API 29) trở lên.
- Mở thư mục project, Gradle Sync rồi Run.
- Nếu emulator chưa có ảnh, chụp ảnh bằng Camera hoặc thêm ảnh vào thư mục Pictures của emulator và đợi MediaStore cập nhật.
- Nhấn Load Photos, cấp quyền, xem danh sách và chọn ảnh để xem trước. Android 14+ cho phép cấp quyền toàn bộ hoặc một phần. Nếu từ chối vĩnh viễn, cấp lại quyền trong Settings > Apps > Photo Viewer > Permissions.

## Code chính

- MainActivity: giao diện, quyền, sự kiện.
- PhotoDataSource: truy vấn ContentResolver.query(), đọc Cursor, tự đóng Cursor bằng try-with-resources.
- Photo: chứa ID, tên, URI ảnh.
- PhotoAdapter: đưa dữ liệu lên GridView, tải thumbnail bằng ContentResolver.
- AppConstants: URI và hằng số chung.

Luồng: Activity -> ContentResolver -> MediaProvider -> dữ liệu ảnh -> Cursor -> ArrayList<Photo> -> Adapter -> GridView.

Bài thực hành chỉ đọc ảnh được cấp quyền, không sửa/xóa ảnh, không dùng SQLite riêng, không đọc ảnh chỉ có trên cloud. Không tự tạo ContentProvider vì MediaProvider của Android đã cung cấp dữ liệu. CursorLoader trong slide được thay bằng ExecutorService để query ngoài UI thread, còn Cursor và ContentResolver giữ nguyên. Preview là ảnh thu nhỏ có kích thước giới hạn, không phải ảnh gốc toàn độ phân giải.

## Kiểm thử thủ công

1. Cấp toàn bộ quyền, kiểm tra danh sách tên và ảnh.
2. Android 14+: cấp quyền một phần, kiểm tra chỉ hiện ảnh được chọn, chọn thêm ảnh.
3. Từ chối quyền, kiểm tra thông báo và thử lại.
4. Thư viện trống: hiển thị thông báo, không crash.
5. Nhấn ảnh để mở preview, đóng rồi tải lại.
6. Xoay màn hình, quay lại sau khi đổi quyền, kiểm tra ảnh và trạng thái được cập nhật.

Chưa xác nhận build hoặc chạy emulator nếu chưa thực hiện các bước trên.
