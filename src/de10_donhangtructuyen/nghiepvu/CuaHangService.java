package de10_donhangtructuyen.nghiepvu;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.GioHang;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.PhuongThucThanhToan;
import de10_donhangtructuyen.model.TrangThaiDon;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Phục vụ chức năng F01, F02, F03, F04, F05, F06, F09 (xử lý nghiệp vụ độc lập mạng)
public class CuaHangService {
    private KhoDuLieu khoDuLieu;
    private ConcurrentHashMap<String, GioHang> gioHangTheoKhach;

    public CuaHangService(KhoDuLieu khoDuLieu) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void themVaoGio(String maKhach, String maSp, int soLuong) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public GioHang xemGio(String maKhach) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void xoaKhoiGio(String maKhach, String maSp) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Optional<MaGiamGia> timMaGiamGia(String ma) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public DonHang datDon(String maKhach, String maGiam, PhuongThucThanhToan thanhToan)
            throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public TrangThaiDon xemTrangThai(String maDon) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void chuyenTrangThai(String maDon, TrangThaiDon trangThaiMoi) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void capNhatTrangThaiTuDong() throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
