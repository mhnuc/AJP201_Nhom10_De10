package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F03 (mã giảm giá)
public record MaGiamGia(String ma, double phanTramGiam, boolean conHieuLuc) implements Serializable {
    private static final long serialVersionUID = 1L;

    public MaGiamGia {
        if (ma == null || ma.isBlank()) {
            throw new IllegalArgumentException("Ma giam gia khong duoc rong");
        }
        if (phanTramGiam <= 0 || phanTramGiam > 100) {
            throw new IllegalArgumentException("Phan tram giam phai trong khoang (0, 100]");
        }
        ma = ma.trim().toUpperCase();
    }

    public double apDungCho(double tamTinh) {
        if (tamTinh <= 0) {
            return 0.0;
        }
        double ketQua = tamTinh * (1.0 - phanTramGiam / 100.0);
        return Math.max(0.0, ketQua);
    }
}
