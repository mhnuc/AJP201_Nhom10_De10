package de10_donhangtructuyen.luutru;

import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.SanPham;
import java.io.Serializable;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Phục vụ chức năng F01, F05, F11 (lưu trữ và tuần tự hóa dữ liệu sản phẩm, đơn hàng)
public class KhoDuLieu implements Serializable {
    private static final long serialVersionUID = 1L;

    private Map<String, SanPham> sanPhams;
    private ConcurrentHashMap<String, DonHang> donHangs;
    private Map<String, MaGiamGia> maGiamGias;

    public KhoDuLieu() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void themSanPham(SanPham sp) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Optional<SanPham> timSanPham(String maSp) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void themMaGiamGia(MaGiamGia maGiamGia) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Optional<MaGiamGia> timMaGiamGia(String ma) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void luuDonHang(DonHang donHang) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Optional<DonHang> timDonHang(String maDon) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Collection<DonHang> layTatCaDonHang() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void luuTep(String duongDan) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public static KhoDuLieu napTep(String duongDan) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
