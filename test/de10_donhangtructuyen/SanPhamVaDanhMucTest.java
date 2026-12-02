package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.SanPham;
import java.util.Optional;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F01: Quản lý danh mục sản phẩm & tồn kho
public class SanPhamVaDanhMucTest {

    @Test
    void taoSanPhamVaThemVaoKhoThanhCong() throws DonHangException {
        KhoDuLieu kho = new KhoDuLieu();
        SanPham sp = new SanPham("SP01", "Ban phim co", 1200000, 10);
        kho.themSanPham(sp);

        Optional<SanPham> timThay = kho.timSanPham("SP01");
        assertTrue(timThay.isPresent());
        assertEquals("Ban phim co", timThay.get().getTen());
        assertEquals(1200000, timThay.get().getGia());
        assertEquals(10, timThay.get().getTonKho());
    }

    @Test
    void taoSanPhamKhongHopLeNemNgoaiLe() {
        assertThrows(DonHangException.class, () -> new SanPham("", "Ten", 10000, 5));
        assertThrows(DonHangException.class, () -> new SanPham(null, "Ten", 10000, 5));
        assertThrows(DonHangException.class, () -> new SanPham("SP01", "  ", 10000, 5));
        assertThrows(DonHangException.class, () -> new SanPham("SP01", "Ten", -1, 5));
        assertThrows(DonHangException.class, () -> new SanPham("SP01", "Ten", 10000, -1));
    }

    @Test
    void tonKhoBangKhongVanTaoDuocNhungKhongTruDuoc() throws DonHangException {
        SanPham sp = new SanPham("SP02", "Chuot khong day", 350000, 0);
        assertEquals(0, sp.getTonKho());
        assertThrows(DonHangException.class, () -> sp.truTon(1));
    }

    @Test
    void truVaCongTonKhoDungSoLuongVaKiemTraBien() throws DonHangException {
        SanPham sp = new SanPham("SP03", "Tai nghe", 500000, 5);
        sp.truTon(3);
        assertEquals(2, sp.getTonKho());

        assertThrows(DonHangException.class, () -> sp.truTon(3));
        assertThrows(DonHangException.class, () -> sp.truTon(0));
        assertThrows(DonHangException.class, () -> sp.truTon(-2));

        sp.congTon(8);
        assertEquals(10, sp.getTonKho());
        assertThrows(DonHangException.class, () -> sp.congTon(0));
        assertThrows(DonHangException.class, () -> sp.congTon(-1));
    }

    @Test
    void themSanPhamTrungMaHoacNullNemNgoaiLe() throws DonHangException {
        KhoDuLieu kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "SP A", 10000, 5));

        assertThrows(DonHangException.class, () -> kho.themSanPham(null));
        assertThrows(DonHangException.class,
                () -> kho.themSanPham(new SanPham("SP01", "SP B", 20000, 3)));
    }

    @Test
    void timSanPhamKhongTonTaiTraVeOptionalRong() throws DonHangException {
        KhoDuLieu kho = new KhoDuLieu();
        assertTrue(kho.timSanPham("KHONG_CO").isEmpty());
        assertTrue(kho.timSanPham("").isEmpty());
        assertTrue(kho.timSanPham(null).isEmpty());
    }
}
