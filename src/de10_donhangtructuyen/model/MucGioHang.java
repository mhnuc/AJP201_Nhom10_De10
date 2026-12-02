package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F02 (một dòng sản phẩm trong giỏ hàng)
public record MucGioHang(String maSp, int soLuong, double donGia) implements Serializable {
    private static final long serialVersionUID = 1L;

    public MucGioHang {
        if (maSp == null || maSp.isBlank()) {
            throw new IllegalArgumentException("Ma san pham khong duoc rong");
        }
        if (soLuong <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0");
        }
        if (donGia < 0) {
            throw new IllegalArgumentException("Don gia khong duoc am");
        }
        maSp = maSp.trim();
    }
}
