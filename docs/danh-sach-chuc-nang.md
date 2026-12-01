# Danh sách chức năng — Đề 10: Đơn hàng cửa hàng trực tuyến

- **Học phần:** AJP201 — Lập trình Java nâng cao
- **Đề tài:** Đ10 — Đơn hàng cửa hàng trực tuyến (`main.pdf`, trang 10)
- **Phạm vi kỹ thuật:** Chỉ sử dụng các kỹ thuật Java có trong slide Chương 1 đến Chương 6 (`Ch1` – `Ch6`).
- **Thứ tự bảng:** Sắp xếp theo thứ tự ưu tiên triển khai (Phần lõi → Phần phải làm → Phần mở rộng).

| Mã | Chức năng | Nguồn (Phần lõi / Phải làm / Mở rộng) | Trường hợp biên | Kỹ thuật Java (chương) | Phụ thuộc | Người phụ trách |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **F01** | Quản lý danh mục sản phẩm & tồn kho | Phần lõi | Mã sản phẩm không tồn tại; số lượng tồn `= 0`; nhập số lượng hoặc giá âm | `class (Ch1)`, `private / final (Ch1)`, `Map / HashMap (Ch3)`, `custom exception (Ch6)` | Không | Thành viên 1 |
| **F02** | Quản lý giỏ hàng theo phiên khách (`GIO`) | Phần lõi | Thêm số lượng `<= 0`; thêm vượt tồn hiện tại; xóa/cập nhật sản phẩm chưa có trong giỏ; xem giỏ rỗng | `List / ArrayList (Ch3)`, `Map / HashMap (Ch3)`, `record (Ch6)` | F01 | Thành viên 1 |
| **F03** | Áp dụng mã giảm giá khi đặt hàng | Phải làm | Mã giảm giá không tồn tại, rỗng/`null`, hoặc số tiền giảm vượt quá tổng tiền đơn hàng | `Map / HashMap (Ch3)`, `Optional (Ch6)`, `map / orElse (Ch6)`, `record (Ch6)` | F02 | Thành viên 1 |
| **F04** | Xử lý phương thức thanh toán | Phải làm | Phương thức thanh toán không hợp lệ; thiếu thông tin thanh toán; số tiền thanh toán `<= 0` | `sealed interface / permits (Ch6)`, `record (Ch6)`, `switch expression (Ch6)` | F02 | Thành viên 1 |
| **F05** | Quản lý đơn hàng & kiểm tra chuyển trạng thái hợp lệ (`TRANGTHAI`) | Phải làm | Chuyển trạng thái nhảy cóc hoặc ngược thứ tự; tra cứu mã đơn không tồn tại | `enum nâng cao (Ch6)`, `custom exception (Ch6)`, `record (Ch6)`, `ConcurrentHashMap (Ch5)` | F01, F04 | Thành viên 1 |
| **F06** | Đặt đơn đồng thời & trừ tồn kho an toàn luồng (`DAT`) | Phải làm | Nhiều khách đặt cùng một sản phẩm khi tồn chỉ đủ cho một đơn (tránh âm tồn); giỏ hàng rỗng khi đặt | `synchronized (Ch4)`, `custom exception (Ch6)` | F01, F02, F03, F04, F05 | Thành viên 2 |
| **F07** | Máy chủ TCP đa luồng & xử lý giao thức lệnh (`GIO`, `DAT`, `TRANGTHAI`) | Phải làm | Lệnh sai cú pháp, thiếu tham số; máy khách ngắt kết nối đột ngột (`readLine() == null`); nhiều máy khách kết nối cùng lúc | `ServerSocket / Socket (Ch5)`, `BufferedReader / PrintWriter auto-flush (Ch5)`, `Runnable / ClientHandler (Ch5)`, `ExecutorService / newFixedThreadPool (Ch4, Ch5)`, `try-with-resources (Ch6)`, `switch expression (Ch6)` | F02, F05, F06 | Thành viên 2 |
| **F08** | Máy khách TCP gửi lệnh và nhận phản hồi | Phải làm | Máy chủ chưa khởi động hoặc mất kết nối giữa chừng; người dùng nhập dòng trống hoặc sai lệnh | `Socket (Ch5)`, `BufferedReader / InputStreamReader (Ch5)`, `PrintWriter (Ch5)`, `try-with-resources (Ch6)` | F07 | Thành viên 2 |
| **F09** | Luồng nền tự động chuyển trạng thái đơn theo thời gian (đang giao, đã giao) | Phải làm | Đơn đã hủy hoặc đã giao không chuyển tiếp; xung đột đọc/ghi khi khách đang gọi `TRANGTHAI`; dừng luồng sạch khi tắt máy chủ | `Runnable / Thread.sleep (Ch4)`, `ExecutorService (Ch4)`, `synchronized / volatile (Ch4)`, `ConcurrentHashMap (Ch5)`, `enum nâng cao (Ch6)` | F05, F07 | Thành viên 2 |
| **F10** | Thống kê doanh thu theo ngày và theo sản phẩm | Phải làm | Chưa có đơn hàng nào; ngày không phát sinh đơn; đơn chưa hợp lệ/đã hủy không tính vào doanh thu | `Streams API (Ch2)`, `Collectors.groupingBy (Ch2)`, `Lambda / Method reference :: (Ch2)`, `TreeMap (Ch3)` | F05 | Thành viên 1 |
| **F11** | Lưu và nạp dữ liệu sản phẩm, đơn hàng ra tệp | Phải làm | Tệp chưa tồn tại khi chạy lần đầu; tệp hỏng hoặc lệch `serialVersionUID`; lỗi I/O khi đọc/ghi | `Serializable (Ch5)`, `ObjectOutputStream / ObjectInputStream (Ch5)`, `serialVersionUID (Ch5)`, `try-with-resources (Ch6)`, `custom exception (Ch6)` | F01, F05 | Thành viên 1 |
| **F12** | Thống kê sản phẩm bán chạy theo tuần | Mở rộng | Tuần chưa có đơn hoàn tất; nhiều sản phẩm đồng hạng số lượng bán; không có sản phẩm phù hợp | `Streams API (Ch2)`, `Collectors.groupingBy (Ch2)`, `Lambda (Ch2)`, `Comparator / reversed (Ch3)`, `Optional (Ch6)` | F05, F10 | Thành viên 1 |

> **Ghi chú phân công:** Thay `Thành viên 1`, `Thành viên 2` bằng tên cụ thể của các thành viên trong nhóm (tối đa 2 sinh viên theo quy định Mục 1.2 trong `main.pdf`).
>
> **Ghi chú kỹ thuật:** Cột *Kỹ thuật Java (chương)* chỉ liệt kê các kỹ thuật có mặt trực tiếp trong slide Chương 1–6. Khi triển khai mã nguồn nộp bài theo đúng yêu cầu Đ10, phần luồng nền (`F09`) dùng `ScheduledExecutorService` và phần mở rộng (`F12`) dùng `Collectors.collectingAndThen`; toàn bộ dự án tổ chức theo `package (Ch1, Ch6)` và đóng gói thành tệp `jar (Ch6)`.
