package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F02 (một dòng sản phẩm trong giỏ hàng)
public record MucGioHang(String maSp, int soLuong, double donGia) implements Serializable {
    private static final long serialVersionUID = 1L;
}
