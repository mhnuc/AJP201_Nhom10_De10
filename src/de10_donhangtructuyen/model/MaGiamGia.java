package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F03 (mã giảm giá)
public record MaGiamGia(String ma, double phanTramGiam, boolean conHieuLuc) implements Serializable {
    private static final long serialVersionUID = 1L;
}
