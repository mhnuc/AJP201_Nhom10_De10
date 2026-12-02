package de10_donhangtructuyen.luutru;

import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.SanPham;
import java.io.Serializable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Phục vụ chức năng F01, F05, F11 (lưu trữ và tuần tự hóa dữ liệu sản phẩm, đơn hàng)
public class KhoDuLieu implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, SanPham> sanPhams;
    private final ConcurrentHashMap<String, DonHang> donHangs;
    private final Map<String, MaGiamGia> maGiamGias;

    public KhoDuLieu() {
        this.sanPhams = new HashMap<>();
        this.donHangs = new ConcurrentHashMap<>();
        this.maGiamGias = new HashMap<>();
    }

    public void themSanPham(SanPham sp) throws DonHangException {
        if (sp == null) {
            throw new DonHangException("San pham khong duoc null");
        }
        if (sanPhams.containsKey(sp.getMaSp())) {
            throw new DonHangException("Ma san pham da ton tai: " + sp.getMaSp());
        }
        sanPhams.put(sp.getMaSp(), sp);
    }

    public Optional<SanPham> timSanPham(String maSp) {
        if (maSp == null || maSp.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(sanPhams.get(maSp.trim()));
    }

    public void themMaGiamGia(MaGiamGia maGiamGia) throws DonHangException {
        if (maGiamGia == null) {
            throw new DonHangException("Ma giam gia khong duoc null");
        }
        if (maGiamGias.containsKey(maGiamGia.ma())) {
            throw new DonHangException("Ma giam gia da ton tai: " + maGiamGia.ma());
        }
        maGiamGias.put(maGiamGia.ma(), maGiamGia);
    }

    public Optional<MaGiamGia> timMaGiamGia(String ma) {
        if (ma == null || ma.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(maGiamGias.get(ma.trim().toUpperCase()));
    }

    public void luuDonHang(DonHang donHang) throws DonHangException {
        if (donHang == null) {
            throw new DonHangException("Don hang khong duoc null");
        }
        donHangs.put(donHang.maDon(), donHang);
    }

    public Optional<DonHang> timDonHang(String maDon) {
        if (maDon == null || maDon.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(donHangs.get(maDon.trim()));
    }

    public Collection<DonHang> layTatCaDonHang() {
        return List.copyOf(donHangs.values());
    }

    public void luuTep(String duongDan) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public static KhoDuLieu napTep(String duongDan) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
