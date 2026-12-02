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
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F05: Quản lý đơn hàng & kiểm chuyển trạng thái hợp lệ (TRANGTHAI)
public class DonHangVaTrangThaiTest {

    private KhoDuLieu kho;
    private CuaHangService service;
    private DonHang donMau;

    @BeforeEach
    void chuanBi() throws DonHangException {
        kho = new KhoDuLieu();
        service = new CuaHangService(kho);
        donMau = new DonHang(
                "DH01",
                "KH01",
                List.of(new MucGioHang("SP01", 2, 100000)),
                LocalDateTime.now(),
                TrangThaiDon.CHO_XAC_NHAN,
                new TienMat(200000),
                200000);
        kho.luuDonHang(donMau);
    }

    @Test
    void chuyenTrangThaiDungThuTuVaHuyDonHopLe() throws DonHangException {
        assertEquals(TrangThaiDon.CHO_XAC_NHAN, service.xemTrangThai("DH01"));

        service.chuyenTrangThai("DH01", TrangThaiDon.DANG_GIAO);
        assertEquals(TrangThaiDon.DANG_GIAO, service.xemTrangThai("DH01"));

        service.chuyenTrangThai("DH01", TrangThaiDon.DA_GIAO);
        assertEquals(TrangThaiDon.DA_GIAO, service.xemTrangThai("DH01"));

        DonHang donHuy = new DonHang(
                "DH02",
                "KH02",
                List.of(new MucGioHang("SP02", 1, 50000)),
                LocalDateTime.now(),
                TrangThaiDon.CHO_XAC_NHAN,
                new ChuyenKhoan("999888"),
                50000);
        kho.luuDonHang(donHuy);
        service.chuyenTrangThai("DH02", TrangThaiDon.DA_HUY);
        assertEquals(TrangThaiDon.DA_HUY, service.xemTrangThai("DH02"));
        assertEquals(2, kho.layTatCaDonHang().size());
    }

    @Test
    void chuyenTrangThaiNhayCocNguocThuTuHoacNullBiTuChoi() throws DonHangException {
        assertFalse(TrangThaiDon.CHO_XAC_NHAN.coTheChuyenSang(TrangThaiDon.DA_GIAO));
        assertFalse(TrangThaiDon.CHO_XAC_NHAN.coTheChuyenSang(TrangThaiDon.CHO_XAC_NHAN));
        assertFalse(TrangThaiDon.CHO_XAC_NHAN.coTheChuyenSang(null));
        assertFalse(TrangThaiDon.DANG_GIAO.coTheChuyenSang(TrangThaiDon.CHO_XAC_NHAN));
        assertFalse(TrangThaiDon.DANG_GIAO.coTheChuyenSang(TrangThaiDon.DA_HUY));
        assertFalse(TrangThaiDon.DA_GIAO.coTheChuyenSang(TrangThaiDon.DANG_GIAO));
        assertFalse(TrangThaiDon.DA_HUY.coTheChuyenSang(TrangThaiDon.DANG_GIAO));

        assertThrows(DonHangException.class,
                () -> service.chuyenTrangThai("DH01", TrangThaiDon.DA_GIAO));
        assertThrows(DonHangException.class,
                () -> service.chuyenTrangThai("DH01", null));

        service.chuyenTrangThai("DH01", TrangThaiDon.DANG_GIAO);
        assertThrows(DonHangException.class,
                () -> service.chuyenTrangThai("DH01", TrangThaiDon.CHO_XAC_NHAN));

        service.chuyenTrangThai("DH01", TrangThaiDon.DA_GIAO);
        assertThrows(DonHangException.class,
                () -> service.chuyenTrangThai("DH01", TrangThaiDon.DANG_GIAO));
    }

    @Test
    void traCuuHoacChuyenTrangThaiDonKhongTonTaiNemNgoaiLe() {
        assertTrue(kho.timDonHang("KHONG_CO").isEmpty());
        assertTrue(kho.timDonHang("").isEmpty());
        assertTrue(kho.timDonHang(null).isEmpty());

        assertThrows(DonHangException.class, () -> service.xemTrangThai("KHONG_CO"));
        assertThrows(DonHangException.class, () -> service.xemTrangThai(""));
        assertThrows(DonHangException.class, () -> service.xemTrangThai(null));
        assertThrows(DonHangException.class,
                () -> service.chuyenTrangThai("KHONG_CO", TrangThaiDon.DANG_GIAO));
    }

    @Test
    void luuDonNullHoacKhoiTaoDonHangSaiNemNgoaiLe() {
        assertThrows(DonHangException.class, () -> kho.luuDonHang(null));

        LocalDateTime now = LocalDateTime.now();
        List<MucGioHang> muc = List.of(new MucGioHang("SP01", 1, 10000));
        TienMat tm = new TienMat(10000);

        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("", "KH01", muc, now, TrangThaiDon.CHO_XAC_NHAN, tm, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("DH03", null, muc, now, TrangThaiDon.CHO_XAC_NHAN, tm, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("DH03", "KH01", List.of(), now, TrangThaiDon.CHO_XAC_NHAN, tm, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("DH03", "KH01", muc, null, TrangThaiDon.CHO_XAC_NHAN, tm, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("DH03", "KH01", muc, now, null, tm, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("DH03", "KH01", muc, now, TrangThaiDon.CHO_XAC_NHAN, null, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> new DonHang("DH03", "KH01", muc, now, TrangThaiDon.CHO_XAC_NHAN, tm, -1));
    }
}
