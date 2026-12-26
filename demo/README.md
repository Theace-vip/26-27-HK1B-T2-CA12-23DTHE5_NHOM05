# Chương trình chạy thử

Thư mục này chứa các chương trình dùng để kiểm tra nhanh từng phần của dự án.
Không cần NetBeans, chỉ cần JDK 21.

## Biên dịch

Từ thư mục gốc của repo:

```bash
mkdir -p build/classes build/demo-classes
find src -name "*.java" > build/sources.txt
javac -encoding UTF-8 -d build/classes @build/sources.txt
javac -encoding UTF-8 -cp build/classes -d build/demo-classes demo/*.java
```

## Chạy

- `Issue4Test` – kiểm tra bỏ qua khung hình trùng lặp (Issue #4):

```bash
java -cp "build/classes;build/demo-classes" Issue4Test
```

Kết quả mong đợi: dòng cuối là `ISSUE4_OK`.

- `Issue12Test` – kiểm tra thu nhỏ ảnh, tự chỉnh JPEG/FPS, nhiều Client, chọn màn hình (Issue #12):

```bash
java -cp "build/classes;build/demo-classes" Issue12Test
```

Kết quả mong đợi: dòng cuối là `ISSUE12_OK`.

- `Demo` – chụp màn hình thật và gửi 5 khung JPEG qua loopback; cần truyền thư mục để lưu ảnh:

```bash
mkdir -p build/demo-output
java -cp "build/classes;build/demo-classes" Demo build/demo-output
```

Kết quả mong đợi: dòng cuối là `DEMO_OK`, sinh ra `build/demo-output/frame0.jpg` … `frame4.jpg`.

> Trên Linux/macOS thay dấu `;` trong `-cp` bằng dấu `:`.
