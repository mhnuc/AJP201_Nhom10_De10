# CLAUDE.md

Behavioral guidelines to reduce common LLM coding mistakes. Merge with project-specific instructions as needed.

**Tradeoff:** These guidelines bias toward caution over speed. For trivial tasks, use judgment.

## 1. Think Before Coding

**Don't assume. Don't hide confusion. Surface tradeoffs.**

Before implementing:
- State your assumptions explicitly. If uncertain, ask.
- If multiple interpretations exist, present them - don't pick silently.
- If a simpler approach exists, say so. Push back when warranted.
- If something is unclear, stop. Name what's confusing. Ask.

## 2. Simplicity First

**Minimum code that solves the problem. Nothing speculative.**

- No features beyond what was asked.
- No abstractions for single-use code.
- No "flexibility" or "configurability" that wasn't requested.
- No error handling for impossible scenarios.
- If you write 200 lines and it could be 50, rewrite it.

Ask yourself: "Would a senior engineer say this is overcomplicated?" If yes, simplify.

## 3. Surgical Changes

**Touch only what you must. Clean up only your own mess.**

When editing existing code:
- Don't "improve" adjacent code, comments, or formatting.
- Don't refactor things that aren't broken.
- Match existing style, even if you'd do it differently.
- If you notice unrelated dead code, mention it - don't delete it.

When your changes create orphans:
- Remove imports/variables/functions that YOUR changes made unused.
- Don't remove pre-existing dead code unless asked.

The test: Every changed line should trace directly to the user's request.

## 4. Goal-Driven Execution

**Define success criteria. Loop until verified.**

Transform tasks into verifiable goals:
- "Add validation" → "Write tests for invalid inputs, then make them pass"
- "Fix the bug" → "Write a test that reproduces it, then make it pass"
- "Refactor X" → "Ensure tests pass before and after"

For multi-step tasks, state a brief plan:
```
1. [Step] → verify: [check]
2. [Step] → verify: [check]
3. [Step] → verify: [check]
```

Strong success criteria let you loop independently. Weak criteria ("make it work") require constant clarification.

---

**These guidelines are working if:** fewer unnecessary changes in diffs, fewer rewrites due to overcomplication, and clarifying questions come before implementation rather than after mistakes.

## Dự án

- **Đề tài và tài liệu:** Đề 10 `"Đơn hàng cửa hàng trực tuyến"` trong `main.pdf` (trang 10); bảng chức năng trong `docs/danh-sach-chuc-nang.md`; các sơ đồ thiết kế trong `docs/so-do/`.
- **Cấu trúc package và các tầng:** Package gốc `de10_donhangtructuyen` gồm 4 tầng:
  - `de10_donhangtructuyen.model`: thực thể, `record`, `enum`, `sealed interface`, `DonHangException`.
  - `de10_donhangtructuyen.luutru`: `KhoDuLieu` (tuần tự hóa, đọc/ghi tệp).
  - `de10_donhangtructuyen.nghiepvu`: `CuaHangService`, `LuongNenTrangThai`, `DichVuThongKe`. **Tầng nghiệp vụ tuyệt đối không phụ thuộc giao diện hay mạng.**
  - `de10_donhangtructuyen.mang`: `TcpServer`, `ClientHandler`, `TcpClient`.
- **Cách diễn đạt thất bại dùng chung:** Ném ngoại lệ nghiệp vụ `DonHangException` (kết hợp `Optional` cho các phép tra cứu có thể vắng mặt như mã giảm giá, đơn hàng, sản phẩm).
- **Nền tảng và thư viện:** Java 21+ (máy đang dùng JDK 26), chỉ dùng thư viện chuẩn JDK, không thêm thư viện ngoài nào khác ngoài **JUnit 5** (cho kiểm thử trong `test/`).
- **Phạm vi kỹ thuật:** Chỉ dùng kỹ thuật có trong slide các chương đã học (`chuong-01-slide.pdf` … `chuong-06-slide.pdf`), kết hợp đúng các kỹ thuật bắt buộc của Đề 10.
- **Tài nguyên và trạng thái:** Luôn đóng tệp, socket, luồng bằng `try-with-resources`; không dùng biến toàn cục.
- **Quy trình phát triển:** Mỗi lần chỉ làm đúng **một** chức năng trong `docs/danh-sach-chuc-nang.md`; viết test trước (gồm các trường hợp biên), không sửa test cho xanh.
- **Lệnh biên dịch và chạy chương trình (từ `README.md`):**
  - Biên dịch:
    ```powershell
    New-Item -ItemType Directory -Force -Path bin | Out-Null
    $files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    & "C:\Program Files\Java\jdk-26\bin\javac.exe" -encoding UTF-8 -d bin $files
    ```
  - Chạy máy chủ TCP:
    ```powershell
    java -cp bin de10_donhangtructuyen.mang.TcpServer
    ```
  - Chạy máy khách TCP:
    ```powershell
    java -cp bin de10_donhangtructuyen.mang.TcpClient
    ```
- **Ngôn ngữ giao tiếp:** Luôn trả lời bằng tiếng Việt.
