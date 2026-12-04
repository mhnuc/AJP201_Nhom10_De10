# Đề 10: Đơn hàng cửa hàng trực tuyến (AJP201)

Ứng dụng mạng client-server TCP đa luồng phục vụ quản lý sản phẩm, giỏ hàng, đặt đơn đồng thời, thanh toán, chuyển trạng thái đơn tự động và thống kê doanh thu.

## Cây thư mục

```text
Java/
├── src/
│   └── de10_donhangtructuyen/
│       ├── model/
│       │   ├── DonHangException.java
│       │   ├── TrangThaiDon.java
│       │   ├── PhuongThucThanhToan.java
│       │   ├── TienMat.java
│       │   ├── ChuyenKhoan.java
│       │   ├── TheTinDung.java
│       │   ├── SanPham.java
│       │   ├── MucGioHang.java
│       │   ├── GioHang.java
│       │   ├── MaGiamGia.java
│       │   └── DonHang.java
│       ├── luutru/
│       │   └── KhoDuLieu.java
│       ├── nghiepvu/
│       │   ├── CuaHangService.java
│       │   ├── LuongNenTrangThai.java
│       │   └── DichVuThongKe.java
│       └── mang/
│           ├── TcpServer.java
│           ├── ClientHandler.java
│           └── TcpClient.java
├── lib/
│   └── junit-platform-console-standalone-1.14.5.jar
├── test/
│   └── de10_donhangtructuyen/
│       └── SetupMauTest.java
├── docs/
│   ├── danh-sach-chuc-nang.md
│   └── so-do/
├── data/
├── kiemthu.bat
└── README.md
```

## Lệnh biên dịch

Chạy tại thư mục gốc dự án (`Java/`):

```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "C:\Program Files\Java\jdk-26\bin\javac.exe" -encoding UTF-8 -d bin $files
```

*(Nếu `javac` đã nằm trong `PATH` của terminal, có thể thay đường dẫn đầy đủ bằng `javac`.)*

## Lệnh chạy chương trình

1. **Khởi động máy chủ TCP:**

```powershell
java -cp bin de10_donhangtructuyen.mang.TcpServer
```

2. **Chạy máy khách TCP (mở một hoặc nhiều cửa sổ terminal khác):**

```powershell
java -cp bin de10_donhangtructuyen.mang.TcpClient
```

## Lệnh biên dịch và chạy kiểm thử (JUnit 5)

### Chạy tự động bằng một lệnh (`kiemthu.bat`)

Tại thư mục gốc dự án (`Java/`), chạy:

```powershell
.\kiemthu.bat
```

*(Hoặc trong Command Prompt: `kiemthu.bat`.)*

Tệp `kiemthu.bat` sẽ tự động xoá `bin/`, biên dịch lại toàn bộ `src/` và `test/` bằng Java 21, chạy toàn bộ kiểm thử JUnit 5 lặp lại **5 lần** (phù hợp đề đa luồng), in tổng kết `ĐẠT` / `HỎNG` cùng mã thoát tương ứng và lưu toàn bộ log ra `docs/ket-qua-kiem-thu.txt`.

### Chạy thủ công từng bước

1. **Biên dịch cả `src/` và `test/` (thêm `lib/` và `test/` vào classpath):**

```powershell
New-Item -ItemType Directory -Force -Path bin | Out-Null
$files = Get-ChildItem -Path src, test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "C:\Program Files\Java\jdk-26\bin\javac.exe" -encoding UTF-8 -cp "lib\junit-platform-console-standalone-1.14.5.jar;src;test" -d bin $files
```

2. **Chạy toàn bộ kiểm thử bằng JUnit 5:**

```powershell
& "C:\Program Files\Java\jdk-26\bin\java.exe" -jar "lib\junit-platform-console-standalone-1.14.5.jar" execute -cp "bin;lib\junit-platform-console-standalone-1.14.5.jar;test" --scan-class-path
```
