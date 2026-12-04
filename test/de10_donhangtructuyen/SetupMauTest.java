package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.TrangThaiDon;
import org.junit.jupiter.api.Test;

// Kiểm thử mẫu xác nhận JUnit 5 hoạt động với cấu trúc dự án
public class SetupMauTest {

    @Test
    void kiemTraKhoiTaoNgoaiLeNghiepVu() {
        DonHangException ex = new DonHangException("Thong bao loi mau");
        assertEquals("Thong bao loi mau", ex.getMessage());
    }

    @Test
    void kiemTraTrangThaiDonMacDinh() {
        assertEquals(4, TrangThaiDon.values().length);
        assertTrue(TrangThaiDon.CHO_XAC_NHAN.coTheChuyenSang(TrangThaiDon.DANG_GIAO));
    }
}
