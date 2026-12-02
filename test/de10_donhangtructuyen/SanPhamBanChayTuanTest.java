package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F12: Thống kê sản phẩm bán chạy theo tuần
class SanPhamBanChayTuanTest {

    private KhoDuLieu kho;
    private DichVuThongKe thongKe;
    private final LocalDate dauTuan = LocalDate.of(2026, 12, 1);

    @BeforeEach
    void chuanBi() {
        kho = new KhoDuLieu();
        thongKe = new DichVuThongKe(kho);
    }

    @Test
    void timSanPhamBanChayNhatTrongTuanChinhXac() throws DonHangException {
        kho.luuDonHang(new DonHang(
                "DH1", "KH1",
                List.of(new MucGioHang("SP01", 2, 100000), new MucGioHang("SP02", 3, 50000)),
                dauTuan.atTime(9, 0),
                TrangThaiDon.DA_GIAO, new TienMat(350000), 350000));

        // Ngay cuoi cung cua tuan (dauTuan + 6)
        kho.luuDonHang(new DonHang(
                "DH2", "KH2",
                List.of(new MucGioHang("SP02", 4, 50000)),
                dauTuan.plusDays(6).atTime(20, 0),
                TrangThaiDon.DA_GIAO, new ChuyenKhoan("123"), 200000));

        // Don chua hoan tat khong duoc tinh
        kho.luuDonHang(new DonHang(
                "DH3", "KH3",
                List.of(new MucGioHang("SP01", 10, 100000)),
                dauTuan.plusDays(2).atTime(10, 0),
                TrangThaiDon.DANG_GIAO, new ChuyenKhoan("456"), 1000000));

        Optional<String> ketQua = thongKe.sanPhamBanChayTuan(dauTuan);
        assertEquals(Optional.of("SP02"), ketQua);
    }

    @Test
    void tuanChuaCoDonHoanTatTraVeOptionalRong() throws DonHangException {
        assertTrue(thongKe.sanPhamBanChayTuan(dauTuan).isEmpty());

        kho.luuDonHang(new DonHang(
                "DH1", "KH1",
                List.of(new MucGioHang("SP01", 2, 100000)),
                dauTuan.atTime(8, 0),
                TrangThaiDon.CHO_XAC_NHAN, new TienMat(200000), 200000));

        kho.luuDonHang(new DonHang(
                "DH2", "KH2",
                List.of(new MucGioHang("SP02", 3, 100000)),
                dauTuan.plusDays(1).atTime(8, 0),
                TrangThaiDon.DANG_GIAO, new ChuyenKhoan("111"), 300000));

        kho.luuDonHang(new DonHang(
                "DH3", "KH3",
                List.of(new MucGioHang("SP03", 5, 100000)),
                dauTuan.plusDays(2).atTime(8, 0),
                TrangThaiDon.DA_HUY, new ChuyenKhoan("222"), 500000));

        assertTrue(thongKe.sanPhamBanChayTuan(dauTuan).isEmpty());
    }

    @Test
    void nhieuSanPhamDongHangSoLuongBanChonThuTuOnDinh() throws DonHangException {
        kho.luuDonHang(new DonHang(
                "DH1", "KH1",
                List.of(new MucGioHang("SP02", 5, 100000), new MucGioHang("SP01", 5, 120000)),
                LocalDateTime.of(2026, 12, 3, 14, 0),
                TrangThaiDon.DA_GIAO, new TienMat(1100000), 1100000));

        assertEquals(Optional.of("SP01"), thongKe.sanPhamBanChayTuan(dauTuan));
    }

    @Test
    void khongCoSanPhamPhuHopNgoaiPhamViTuanVaThamSoNull() throws DonHangException {
        // Truoc ngay bat dau tuan
        kho.luuDonHang(new DonHang(
                "DH1", "KH1",
                List.of(new MucGioHang("SP01", 4, 100000)),
                dauTuan.minusDays(1).atTime(23, 59),
                TrangThaiDon.DA_GIAO, new TienMat(400000), 400000));

        // Tu ngay dau tuan tiep theo (dauTuan + 7)
        kho.luuDonHang(new DonHang(
                "DH2", "KH2",
                List.of(new MucGioHang("SP02", 6, 100000)),
                dauTuan.plusDays(7).atTime(0, 0),
                TrangThaiDon.DA_GIAO, new ChuyenKhoan("999"), 600000));

        assertTrue(thongKe.sanPhamBanChayTuan(dauTuan).isEmpty());
        assertThrows(NullPointerException.class, () -> thongKe.sanPhamBanChayTuan(null));
    }
}
