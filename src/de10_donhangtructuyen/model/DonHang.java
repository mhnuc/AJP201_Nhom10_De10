package de10_donhangtructuyen.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

// Phục vụ chức năng F05, F06, F10, F12 (thông tin đơn hàng)
public record DonHang(
        String maDon,
        String maKhach,
        List<MucGioHang> danhSachMuc,
        LocalDateTime ngayTao,
        TrangThaiDon trangThai,
        PhuongThucThanhToan thanhToan,
        double tongTien
) implements Serializable {
    private static final long serialVersionUID = 1L;

    public DonHang {
        if (maDon == null || maDon.isBlank()) {
            throw new IllegalArgumentException("Ma don hang khong duoc rong");
        }
        if (maKhach == null || maKhach.isBlank()) {
            throw new IllegalArgumentException("Ma khach hang khong duoc rong");
        }
        if (danhSachMuc == null || danhSachMuc.isEmpty()) {
            throw new IllegalArgumentException("Danh sach san pham trong don khong duoc rong");
        }
        if (ngayTao == null || trangThai == null || thanhToan == null) {
            throw new IllegalArgumentException("Thong tin ngay tao, trang thai, thanh toan khong duoc null");
        }
        if (tongTien < 0) {
            throw new IllegalArgumentException("Tong tien don hang khong duoc am");
        }
        maDon = maDon.trim();
        maKhach = maKhach.trim();
        danhSachMuc = List.copyOf(danhSachMuc);
    }

    public DonHang voiTrangThai(TrangThaiDon trangThaiMoi) {
        return new DonHang(maDon, maKhach, danhSachMuc, ngayTao, trangThaiMoi, thanhToan, tongTien);
    }
}
