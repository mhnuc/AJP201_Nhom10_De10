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
├── test/
├── docs/
│   ├── danh-sach-chuc-nang.md
│   └── so-do/
├── data/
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
