package de10_donhangtructuyen.nghiepvu;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.ChuyenKhoan;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.GioHang;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.MucGioHang;
import de10_donhangtructuyen.model.PhuongThucThanhToan;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.model.TheTinDung;
import de10_donhangtructuyen.model.TienMat;
import de10_donhangtructuyen.model.TrangThaiDon;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

// Phục vụ chức năng F01, F02, F03, F04, F05, F06, F09 (xử lý nghiệp vụ độc lập mạng)
public class CuaHangService {
    private final KhoDuLieu khoDuLieu;
    private final ConcurrentHashMap<String, GioHang> gioHangTheoKhach;
    private int boDemDon;

    public CuaHangService(KhoDuLieu khoDuLieu) {
        this.khoDuLieu = Objects.requireNonNull(khoDuLieu, "Kho du lieu khong duoc null");
        this.gioHangTheoKhach = new ConcurrentHashMap<>();
        this.boDemDon = 0;
    }

    public void themVaoGio(String maKhach, String maSp, int soLuong) throws DonHangException {
        String khachChuan = kiemTraMa(maKhach, "Ma khach hang khong duoc rong");
        String spChuan = kiemTraMa(maSp, "Ma san pham khong duoc rong");
        if (soLuong <= 0) {
            throw new DonHangException("So luong them vao gio phai lon hon 0");
        }

        SanPham sp = khoDuLieu.timSanPham(spChuan)
                .orElseThrow(() -> new DonHangException("Khong tim thay san pham: " + spChuan));

        GioHang gio = layHoacTaoGio(khachChuan);
        synchronized (gio) {
            int daCoTrongGio = gio.getDanhSachMuc().stream()
                    .filter(m -> m.maSp().equals(sp.getMaSp()))
                    .mapToInt(MucGioHang::soLuong)
                    .sum();
            if (daCoTrongGio + soLuong > sp.getTonKho()) {
                throw new DonHangException("So luong vuot qua ton kho hien tai: " + sp.getMaSp());
            }
            gio.themMuc(new MucGioHang(sp.getMaSp(), soLuong, sp.getGia()));
        }
    }

    public GioHang xemGio(String maKhach) throws DonHangException {
        String khachChuan = kiemTraMa(maKhach, "Ma khach hang khong duoc rong");
        return layHoacTaoGio(khachChuan);
    }

    public void xoaKhoiGio(String maKhach, String maSp) throws DonHangException {
        String khachChuan = kiemTraMa(maKhach, "Ma khach hang khong duoc rong");
        String spChuan = kiemTraMa(maSp, "Ma san pham khong duoc rong");
        GioHang gio = gioHangTheoKhach.get(khachChuan);
        if (gio == null) {
            throw new DonHangException("Khach hang chua co gio hang: " + khachChuan);
        }
        gio.xoaMuc(spChuan);
    }

    private GioHang layHoacTaoGio(String maKhachChuan) throws DonHangException {
        GioHang gio = gioHangTheoKhach.get(maKhachChuan);
        if (gio == null) {
            GioHang gioMoi = new GioHang(maKhachChuan);
            GioHang gioCu = gioHangTheoKhach.putIfAbsent(maKhachChuan, gioMoi);
            gio = (gioCu != null) ? gioCu : gioMoi;
        }
        return gio;
    }

    private String kiemTraMa(String ma, String thongDiep) throws DonHangException {
        if (ma == null || ma.isBlank()) {
            throw new DonHangException(thongDiep);
        }
        return ma.trim();
    }

    public Optional<MaGiamGia> timMaGiamGia(String ma) {
        return khoDuLieu.timMaGiamGia(ma)
                .filter(MaGiamGia::conHieuLuc);
    }

    public double tinhTongSauGiam(double tamTinh, String maGiam) throws DonHangException {
        if (tamTinh < 0) {
            throw new DonHangException("Tong tien tam tinh khong duoc am");
        }
        return timMaGiamGia(maGiam)
                .map(m -> m.apDungCho(tamTinh))
                .orElse(tamTinh);
    }

    public String xacNhanThanhToan(PhuongThucThanhToan phuongThuc, double soTienCanTra)
            throws DonHangException {
        if (phuongThuc == null) {
            throw new DonHangException("Phuong thuc thanh toan khong duoc null");
        }
        if (soTienCanTra <= 0) {
            throw new DonHangException("So tien can thanh toan phai lon hon 0");
        }
        return switch (phuongThuc) {
            case TienMat tm -> {
                if (tm.soTien() < soTienCanTra) {
                    throw new DonHangException("Tien mat khong du de thanh toan");
                }
                yield "Tien mat (dua " + tm.soTien() + ", tra " + soTienCanTra + ")";
            }
            case ChuyenKhoan ck -> "Chuyen khoan (TK " + ck.soTaiKhoan() + ", tra " + soTienCanTra + ")";
            case TheTinDung ttd -> "The tin dung (****" + ttd.soTheCuoi() + ", tra " + soTienCanTra + ")";
        };
    }

    public DonHang datDon(String maKhach, String maGiam, PhuongThucThanhToan thanhToan)
            throws DonHangException {
        String khachChuan = kiemTraMa(maKhach, "Ma khach hang khong duoc rong");
        GioHang gio = gioHangTheoKhach.get(khachChuan);
        if (gio == null) {
            throw new DonHangException("Khach hang chua co gio hang: " + khachChuan);
        }

        synchronized (gio) {
            List<MucGioHang> danhSachMuc = gio.getDanhSachMuc();
            if (danhSachMuc.isEmpty()) {
                throw new DonHangException("Gio hang dang rong");
            }

            double tamTinh = gio.tinhTamTinh();
            double tongTien = tinhTongSauGiam(tamTinh, maGiam);
            xacNhanThanhToan(thanhToan, tongTien);

            List<MucGioHang> mucSapXep = new ArrayList<>(danhSachMuc);
            mucSapXep.sort(Comparator.comparing(MucGioHang::maSp));

            List<SanPham> sanPhams = new ArrayList<>();
            for (MucGioHang muc : mucSapXep) {
                SanPham sp = khoDuLieu.timSanPham(muc.maSp())
                        .orElseThrow(() -> new DonHangException("Khong tim thay san pham: " + muc.maSp()));
                sanPhams.add(sp);
            }

            khoaVaTruTon(sanPhams, mucSapXep, 0);

            DonHang donHang = new DonHang(
                    sinhMaDon(),
                    khachChuan,
                    danhSachMuc,
                    LocalDateTime.now(),
                    TrangThaiDon.CHO_XAC_NHAN,
                    thanhToan,
                    tongTien);
            khoDuLieu.luuDonHang(donHang);
            gio.xoaTrang();
            return donHang;
        }
    }

    private void khoaVaTruTon(List<SanPham> sanPhams, List<MucGioHang> mucs, int chiSo)
            throws DonHangException {
        if (chiSo == sanPhams.size()) {
            for (int i = 0; i < sanPhams.size(); i++) {
                if (sanPhams.get(i).getTonKho() < mucs.get(i).soLuong()) {
                    throw new DonHangException(
                            "Ton kho khong du cho san pham: " + sanPhams.get(i).getMaSp());
                }
            }
            for (int i = 0; i < sanPhams.size(); i++) {
                sanPhams.get(i).truTon(mucs.get(i).soLuong());
            }
            return;
        }
        synchronized (sanPhams.get(chiSo)) {
            khoaVaTruTon(sanPhams, mucs, chiSo + 1);
        }
    }

    private synchronized String sinhMaDon() {
        boDemDon++;
        return "DH-" + boDemDon;
    }

    public TrangThaiDon xemTrangThai(String maDon) throws DonHangException {
        String maChuan = kiemTraMa(maDon, "Ma don hang khong duoc rong");
        return khoDuLieu.timDonHang(maChuan)
                .map(DonHang::trangThai)
                .orElseThrow(() -> new DonHangException("Khong tim thay don hang: " + maChuan));
    }

    public synchronized void chuyenTrangThai(String maDon, TrangThaiDon trangThaiMoi)
            throws DonHangException {
        String maChuan = kiemTraMa(maDon, "Ma don hang khong duoc rong");
        DonHang donHienTai = khoDuLieu.timDonHang(maChuan)
                .orElseThrow(() -> new DonHangException("Khong tim thay don hang: " + maChuan));
        if (!donHienTai.trangThai().coTheChuyenSang(trangThaiMoi)) {
            throw new DonHangException("Khong the chuyen trang thai tu "
                    + donHienTai.trangThai() + " sang " + trangThaiMoi);
        }
        khoDuLieu.luuDonHang(donHienTai.voiTrangThai(trangThaiMoi));
    }

    public synchronized void capNhatTrangThaiTuDong() throws DonHangException {
        for (DonHang don : khoDuLieu.layTatCaDonHang()) {
            TrangThaiDon moi = switch (don.trangThai()) {
                case CHO_XAC_NHAN -> TrangThaiDon.DANG_GIAO;
                case DANG_GIAO -> TrangThaiDon.DA_GIAO;
                case DA_GIAO, DA_HUY -> null;
            };
            if (moi != null) {
                chuyenTrangThai(don.maDon(), moi);
            }
        }
    }
}
