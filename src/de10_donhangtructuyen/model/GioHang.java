package de10_donhangtructuyen.model;

import java.util.ArrayList;
import java.util.List;

// Phục vụ chức năng F02 (giỏ hàng theo phiên khách)
public class GioHang {
    private final String maKhach;
    private final List<MucGioHang> danhSachMuc;

    public GioHang(String maKhach) throws DonHangException {
        if (maKhach == null || maKhach.isBlank()) {
            throw new DonHangException("Ma khach hang khong duoc rong");
        }
        this.maKhach = maKhach.trim();
        this.danhSachMuc = new ArrayList<>();
    }

    public String getMaKhach() {
        return maKhach;
    }

    public synchronized List<MucGioHang> getDanhSachMuc() {
        return List.copyOf(danhSachMuc);
    }

    public synchronized void themMuc(MucGioHang muc) throws DonHangException {
        if (muc == null) {
            throw new DonHangException("Muc gio hang khong duoc null");
        }
        for (int i = 0; i < danhSachMuc.size(); i++) {
            MucGioHang hienTai = danhSachMuc.get(i);
            if (hienTai.maSp().equals(muc.maSp())) {
                danhSachMuc.set(i, new MucGioHang(
                        hienTai.maSp(),
                        hienTai.soLuong() + muc.soLuong(),
                        muc.donGia()));
                return;
            }
        }
        danhSachMuc.add(muc);
    }

    public synchronized void xoaMuc(String maSp) throws DonHangException {
        if (maSp == null || maSp.isBlank()) {
            throw new DonHangException("Ma san pham khong duoc rong");
        }
        String maChuan = maSp.trim();
        boolean daXoa = danhSachMuc.removeIf(m -> m.maSp().equals(maChuan));
        if (!daXoa) {
            throw new DonHangException("San pham khong co trong gio hang: " + maChuan);
        }
    }

    public synchronized void xoaTrang() {
        danhSachMuc.clear();
    }

    public synchronized double tinhTamTinh() {
        return danhSachMuc.stream()
                .mapToDouble(m -> m.donGia() * m.soLuong())
                .sum();
    }
}
