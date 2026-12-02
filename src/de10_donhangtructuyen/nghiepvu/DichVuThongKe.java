package de10_donhangtructuyen.nghiepvu;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.MucGioHang;
import de10_donhangtructuyen.model.TrangThaiDon;
import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

// Phục vụ chức năng F10, F12 (thống kê doanh thu và sản phẩm bán chạy bằng Streams)
public class DichVuThongKe {
    private final KhoDuLieu khoDuLieu;

    public DichVuThongKe(KhoDuLieu khoDuLieu) {
        this.khoDuLieu = Objects.requireNonNull(khoDuLieu, "Kho du lieu khong duoc null");
    }

    public Map<LocalDate, Double> doanhThuTheoNgay() {
        return khoDuLieu.layTatCaDonHang().stream()
                .filter(don -> don.trangThai() != TrangThaiDon.DA_HUY)
                .collect(Collectors.groupingBy(
                        don -> don.ngayTao().toLocalDate(),
                        TreeMap::new,
                        Collectors.summingDouble(DonHang::tongTien)));
    }

    public Map<String, Double> doanhThuTheoSanPham() {
        return khoDuLieu.layTatCaDonHang().stream()
                .filter(don -> don.trangThai() != TrangThaiDon.DA_HUY)
                .flatMap(don -> don.danhSachMuc().stream())
                .collect(Collectors.groupingBy(
                        MucGioHang::maSp,
                        TreeMap::new,
                        Collectors.summingDouble(m -> m.donGia() * m.soLuong())));
    }

    public Optional<String> sanPhamBanChayTuan(LocalDate ngayBatDauTuan) {
        Objects.requireNonNull(ngayBatDauTuan, "Ngay bat dau tuan khong duoc null");
        LocalDate ngayKetThucTuan = ngayBatDauTuan.plusDays(7);
        return khoDuLieu.layTatCaDonHang().stream()
                .filter(don -> don.trangThai() == TrangThaiDon.DA_GIAO)
                .filter(don -> {
                    LocalDate ngay = don.ngayTao().toLocalDate();
                    return !ngay.isBefore(ngayBatDauTuan) && ngay.isBefore(ngayKetThucTuan);
                })
                .flatMap(don -> don.danhSachMuc().stream())
                .collect(Collectors.collectingAndThen(
                        Collectors.groupingBy(
                                MucGioHang::maSp,
                                Collectors.summingInt(MucGioHang::soLuong)),
                        tongTheoSp -> tongTheoSp.entrySet().stream()
                                .sorted(Map.Entry.<String, Integer>comparingByValue()
                                        .reversed()
                                        .thenComparing(Map.Entry::getKey))
                                .map(Map.Entry::getKey)
                                .findFirst()));
    }
}
