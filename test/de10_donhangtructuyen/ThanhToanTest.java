package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.ChuyenKhoan;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.TheTinDung;
import de10_donhangtructuyen.model.TienMat;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F04: Xử lý phương thức thanh toán
public class ThanhToanTest {

    private CuaHangService service;

    @BeforeEach
    void chuanBi() {
        service = new CuaHangService(new KhoDuLieu());
    }

    @Test
    void xacNhanThanhToanHopLeChoCaBaPhuongThuc() throws DonHangException {
        TienMat tienMat = new TienMat(200000);
        ChuyenKhoan chuyenKhoan = new ChuyenKhoan("123456789");
        TheTinDung theTinDung = new TheTinDung("4321");

        assertTrue(tienMat.moTa().contains("200000"));
        assertTrue(chuyenKhoan.moTa().contains("123456789"));
        assertTrue(theTinDung.moTa().contains("4321"));

        String kq1 = service.xacNhanThanhToan(tienMat, 150000);
        String kq2 = service.xacNhanThanhToan(chuyenKhoan, 150000);
        String kq3 = service.xacNhanThanhToan(theTinDung, 150000);

        assertTrue(kq1.contains("Tien mat"));
        assertTrue(kq2.contains("Chuyen khoan"));
        assertTrue(kq3.contains("The tin dung"));
    }

    @Test
    void phuongThucNullHoacSoTienCanTraKhongDuongNemNgoaiLe() {
        assertThrows(DonHangException.class, () -> service.xacNhanThanhToan(null, 100000));
        assertThrows(DonHangException.class,
                () -> service.xacNhanThanhToan(new ChuyenKhoan("123456"), 0));
        assertThrows(DonHangException.class,
                () -> service.xacNhanThanhToan(new ChuyenKhoan("123456"), -5000));
    }

    @Test
    void tienMatDuaThieuSoVoiTongCanTraNemNgoaiLe() {
        assertThrows(DonHangException.class,
                () -> service.xacNhanThanhToan(new TienMat(100000), 150000));
    }

    @Test
    void thieuHoacSaiThongTinThanhToanNemNgoaiLe() {
        assertThrows(IllegalArgumentException.class, () -> new TienMat(0));
        assertThrows(IllegalArgumentException.class, () -> new TienMat(-1000));
        assertThrows(IllegalArgumentException.class, () -> new ChuyenKhoan(""));
        assertThrows(IllegalArgumentException.class, () -> new ChuyenKhoan(null));
        assertThrows(IllegalArgumentException.class, () -> new TheTinDung(""));
        assertThrows(IllegalArgumentException.class, () -> new TheTinDung(null));
        assertThrows(IllegalArgumentException.class, () -> new TheTinDung("12"));
        assertThrows(IllegalArgumentException.class, () -> new TheTinDung("12ab"));
    }
}
