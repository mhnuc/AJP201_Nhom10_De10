package de10_donhangtructuyen.luutru;

import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.SanPham;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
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
        Path tep = kiemTraDuongDan(duongDan);
        if (Files.isDirectory(tep)) {
            throw new DonHangException("Duong dan la thu muc, khong the ghi tep: " + tep);
        }
        try {
            Path thuMucCha = tep.getParent();
            if (thuMucCha != null) {
                Files.createDirectories(thuMucCha);
            }
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(tep))) {
                oos.writeObject(this);
            }
        } catch (IOException e) {
            throw new DonHangException("Loi I/O khi luu du lieu ra tep: " + e.getMessage(), e);
        }
    }

    public static KhoDuLieu napTep(String duongDan) throws DonHangException {
        Path tep = kiemTraDuongDan(duongDan);
        if (!Files.exists(tep)) {
            return new KhoDuLieu();
        }
        if (Files.isDirectory(tep)) {
            throw new DonHangException("Duong dan la thu muc, khong the doc tep: " + tep);
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(tep))) {
            Object docDuoc = ois.readObject();
            if (!(docDuoc instanceof KhoDuLieu kho)) {
                throw new DonHangException("Du lieu trong tep khong dung dinh dang KhoDuLieu");
            }
            return kho;
        } catch (InvalidClassException e) {
            throw new DonHangException("Tep du lieu lech serialVersionUID hoac khong tuong thich: " + e.getMessage(), e);
        } catch (IOException | ClassNotFoundException e) {
            throw new DonHangException("Loi doc hoac giai ma tep du lieu: " + e.getMessage(), e);
        }
    }

    private static Path kiemTraDuongDan(String duongDan) throws DonHangException {
        if (duongDan == null || duongDan.isBlank()) {
            throw new DonHangException("Duong dan tep khong duoc rong");
        }
        try {
            return Path.of(duongDan.trim());
        } catch (InvalidPathException e) {
            throw new DonHangException("Duong dan tep khong hop le: " + e.getMessage(), e);
        }
    }
}
