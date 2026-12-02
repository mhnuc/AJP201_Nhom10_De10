package de10_donhangtructuyen.model;

// Phục vụ chức năng F04 (thanh toán tiền mặt)
public record TienMat(double soTien) implements PhuongThucThanhToan {
    private static final long serialVersionUID = 1L;

    public TienMat {
        if (soTien <= 0) {
            throw new IllegalArgumentException("So tien mat phai lon hon 0");
        }
    }

    @Override
    public String moTa() {
        return "Tien mat: " + soTien;
    }
}
