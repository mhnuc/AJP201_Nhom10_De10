package de10_donhangtructuyen.model;

import java.util.List;

// Phục vụ chức năng F02 (giỏ hàng theo phiên khách)
public class GioHang {
    private String maKhach;
    private List<MucGioHang> danhSachMuc;

    public GioHang(String maKhach) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public String getMaKhach() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public List<MucGioHang> getDanhSachMuc() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void themMuc(MucGioHang muc) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void xoaMuc(String maSp) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void xoaTrang() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public double tinhTamTinh() {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
