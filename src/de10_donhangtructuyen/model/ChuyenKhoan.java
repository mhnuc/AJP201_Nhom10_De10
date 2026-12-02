package de10_donhangtructuyen.model;

// Phục vụ chức năng F04 (thanh toán chuyển khoản)
public record ChuyenKhoan(String soTaiKhoan) implements PhuongThucThanhToan {
    private static final long serialVersionUID = 1L;

    public ChuyenKhoan {
        if (soTaiKhoan == null || soTaiKhoan.isBlank()) {
            throw new IllegalArgumentException("So tai khoan khong duoc rong");
        }
        soTaiKhoan = soTaiKhoan.trim();
    }

    @Override
    public String moTa() {
        return "Chuyen khoan: " + soTaiKhoan;
    }
}
