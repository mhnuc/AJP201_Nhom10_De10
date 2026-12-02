package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.ChuyenKhoan;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MucGioHang;
import de10_donhangtructuyen.model.TienMat;
import de10_donhangtructuyen.model.TrangThaiDon;
import de10_donhangtructuyen.nghiepvu.DichVuThongKe;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F10: Thống kê doanh thu theo ngày và theo sản phẩm
public class ThongKeDoanhThuTest {

    private KhoDuLieu kho;
    private DichVuThongKe thongKe;

    @BeforeEach
    void chuanBi() {
        kho = new KhoDuLieu();
        thongKe = new DichVuThongKe(kho);
    }

    @Test
    void chuaCoDonHangTraVeMapRong() {
        assertTrue(thongKe.doanhThuTheoNgay().isEmpty());
        assertTrue(thongKe.doanhThuTheoSanPham().isEmpty());
    }

    @Test
    void thongKeDoanhThuTheoNgayVaTheoSanPhamChinhXacVaBoQuaDonHuy() throws DonHangException {
        LocalDate ngay1 = LocalDate.of(2026, 12, 1);
        LocalDate ngay2 = LocalDate.of(2026, 12, 2);
        LocalDate ngay3ChiCoDonHuy = LocalDate.of(2026, 12, 3);

        kho.luuDonHang(new DonHang(
                "DH1", "KH1",
                List.of(new MucGioHang("SP01", 2, 100000), new MucGioHang("SP02", 1, 50000)),
                LocalDateTime.of(2026, 12, 1, 9, 0),
                TrangThaiDon.DA_GIAO, new TienMat(250000), 250000));

        kho.luuDonHang(new DonHang(
                "DH2", "KH2",
                List.of(new MucGioHang("SP01", 1, 100000)),
                LocalDateTime.of(2026, 12, 1, 15, 30),
                TrangThaiDon.DANG_GIAO, new ChuyenKhoan("123"), 100000));

        kho.luuDonHang(new DonHang(
                "DH3", "KH3",
                List.of(new MucGioHang("SP02", 3, 50000)),
                LocalDateTime.of(2026, 12, 2, 10, 0),
                TrangThaiDon.CHO_XAC_NHAN, new ChuyenKhoan("456"), 150000));

        // Đơn đã hủy không được tính vào doanh thu
        kho.luuDonHang(new DonHang(
                "DH4", "KH4",
                List.of(new MucGioHang("SP01", 5, 100000)),
                LocalDateTime.of(2026, 12, 3, 11, 0),
                TrangThaiDon.DA_HUY, new ChuyenKhoan("789"), 500000));

        Map<LocalDate, Double> theoNgay = thongKe.doanhThuTheoNgay();
        assertEquals(2, theoNgay.size());
        assertEquals(350000.0, theoNgay.get(ngay1));
        assertEquals(150000.0, theoNgay.get(ngay2));
        assertFalse(theoNgay.containsKey(ngay3ChiCoDonHuy));
        assertEquals(List.of(ngay1, ngay2), new ArrayList<>(theoNgay.keySet()));

        Map<String, Double> theoSanPham = thongKe.doanhThuTheoSanPham();
        assertEquals(2, theoSanPham.size());
        assertEquals(300000.0, theoSanPham.get("SP01"));
        assertEquals(200000.0, theoSanPham.get("SP02"));
    }

    @Test
    void khoiTaoVoiKhoNullNemNgoaiLe() {
        assertThrows(NullPointerException.class, () -> new DichVuThongKe(null));
    }
}
