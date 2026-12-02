package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F03: Áp dụng mã giảm giá khi đặt hàng
public class MaGiamGiaTest {

    private KhoDuLieu kho;
    private CuaHangService service;

    @BeforeEach
    void chuanBi() throws DonHangException {
        kho = new KhoDuLieu();
        kho.themMaGiamGia(new MaGiamGia("GIAM10", 10.0, true));
        kho.themMaGiamGia(new MaGiamGia("GIAM100", 100.0, true));
        kho.themMaGiamGia(new MaGiamGia("HETHAN", 20.0, false));
        service = new CuaHangService(kho);
    }

    @Test
    void timVaApDungMaGiamGiaHopLeThanhCong() throws DonHangException {
        Optional<MaGiamGia> ma = service.timMaGiamGia("giam10");
        assertTrue(ma.isPresent());
        assertEquals(90000.0, service.tinhTongSauGiam(100000.0, "giam10"));
    }

    @Test
    void maKhongTonTaiHoacRongNullTraVeOptionalRongVaKhongGiam() throws DonHangException {
        assertTrue(service.timMaGiamGia("KHONGCO").isEmpty());
        assertTrue(service.timMaGiamGia("").isEmpty());
        assertTrue(service.timMaGiamGia(null).isEmpty());

        assertEquals(100000.0, service.tinhTongSauGiam(100000.0, "KHONGCO"));
        assertEquals(100000.0, service.tinhTongSauGiam(100000.0, ""));
        assertEquals(100000.0, service.tinhTongSauGiam(100000.0, null));
    }

    @Test
    void maHetHieuLucKhongDuocApDung() throws DonHangException {
        assertTrue(kho.timMaGiamGia("HETHAN").isPresent());
        assertTrue(service.timMaGiamGia("HETHAN").isEmpty());
        assertEquals(100000.0, service.tinhTongSauGiam(100000.0, "HETHAN"));
    }

    @Test
    void giamToiDaKhongAmVaKiemTraBienKhoiTao() throws DonHangException {
        assertEquals(0.0, service.tinhTongSauGiam(100000.0, "GIAM100"));
        assertThrows(DonHangException.class, () -> service.tinhTongSauGiam(-1.0, "GIAM10"));

        assertThrows(DonHangException.class, () -> kho.themMaGiamGia(null));
        assertThrows(DonHangException.class,
                () -> kho.themMaGiamGia(new MaGiamGia("GIAM10", 15.0, true)));

        assertThrows(IllegalArgumentException.class, () -> new MaGiamGia("", 10.0, true));
        assertThrows(IllegalArgumentException.class, () -> new MaGiamGia(null, 10.0, true));
        assertThrows(IllegalArgumentException.class, () -> new MaGiamGia("MA01", 0.0, true));
        assertThrows(IllegalArgumentException.class, () -> new MaGiamGia("MA01", -5.0, true));
        assertThrows(IllegalArgumentException.class, () -> new MaGiamGia("MA01", 101.0, true));
    }
}
