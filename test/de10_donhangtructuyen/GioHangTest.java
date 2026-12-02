package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.GioHang;
import de10_donhangtructuyen.model.MucGioHang;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F02: Quản lý giỏ hàng theo phiên khách (GIO)
public class GioHangTest {

    private KhoDuLieu kho;
    private CuaHangService service;

    @BeforeEach
    void chuanBi() throws DonHangException {
        kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim", 100000, 5));
        kho.themSanPham(new SanPham("SP02", "Chuot", 50000, 3));
        service = new CuaHangService(kho);
    }

    @Test
    void xemGioRongKhiKhachChuaThemSanPham() throws DonHangException {
        GioHang gio = service.xemGio("KH01");
        assertEquals("KH01", gio.getMaKhach());
        assertTrue(gio.getDanhSachMuc().isEmpty());
        assertEquals(0.0, gio.tinhTamTinh());
    }

    @Test
    void themSanPhamVaoGioCongDonVaTinhTamTinh() throws DonHangException {
        service.themVaoGio("KH01", "SP01", 2);
        service.themVaoGio("KH01", "SP01", 1);
        service.themVaoGio("KH01", "SP02", 2);

        GioHang gio = service.xemGio("KH01");
        assertEquals(2, gio.getDanhSachMuc().size());
        assertEquals(400000.0, gio.tinhTamTinh());
    }

    @Test
    void themSoLuongKhongDuongHoacVuotTonNemNgoaiLe() throws DonHangException {
        assertThrows(DonHangException.class, () -> service.themVaoGio("KH01", "SP01", 0));
        assertThrows(DonHangException.class, () -> service.themVaoGio("KH01", "SP01", -3));
        assertThrows(DonHangException.class, () -> service.themVaoGio("KH01", "SP01", 6));

        service.themVaoGio("KH01", "SP01", 4);
        assertThrows(DonHangException.class, () -> service.themVaoGio("KH01", "SP01", 2));
        assertEquals(400000.0, service.xemGio("KH01").tinhTamTinh());
    }

    @Test
    void sanPhamKhongTonTaiHoacThamSoRongNemNgoaiLe() {
        assertThrows(DonHangException.class, () -> service.themVaoGio("KH01", "SP999", 1));
        assertThrows(DonHangException.class, () -> service.themVaoGio("", "SP01", 1));
        assertThrows(DonHangException.class, () -> service.themVaoGio(null, "SP01", 1));
        assertThrows(DonHangException.class, () -> service.themVaoGio("KH01", "", 1));
        assertThrows(DonHangException.class, () -> service.xemGio("  "));
        assertThrows(IllegalArgumentException.class, () -> new MucGioHang("", 1, 1000));
        assertThrows(IllegalArgumentException.class, () -> new MucGioHang("SP01", 0, 1000));
    }

    @Test
    void xoaSanPhamKhoiGioVaTruongHopChuaCoTrongGio() throws DonHangException {
        assertThrows(DonHangException.class, () -> service.xoaKhoiGio("KH01", "SP01"));

        service.themVaoGio("KH01", "SP01", 2);
        service.themVaoGio("KH01", "SP02", 1);
        assertThrows(DonHangException.class, () -> service.xoaKhoiGio("KH01", "SP999"));

        service.xoaKhoiGio("KH01", "SP01");
        GioHang gio = service.xemGio("KH01");
        assertEquals(1, gio.getDanhSachMuc().size());
        assertEquals(50000.0, gio.tinhTamTinh());
    }
}
