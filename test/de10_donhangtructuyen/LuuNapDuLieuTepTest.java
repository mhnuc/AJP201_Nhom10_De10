package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.MucGioHang;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.model.TienMat;
import de10_donhangtructuyen.model.TrangThaiDon;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LuuNapDuLieuTepTest {

    @TempDir
    Path tempDir;

    @Test
    void luuVaNapDuLieuSanPhamDonHangMaGiamGiaThanhCong() throws Exception {
        KhoDuLieu kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim co", 1200000, 10));
        kho.themMaGiamGia(new MaGiamGia("GIAM10", 10, true));
        DonHang don = new DonHang(
                "DH01",
                "KH01",
                List.of(new MucGioHang("SP01", 2, 1200000)),
                LocalDateTime.of(2026, 12, 1, 9, 30),
                TrangThaiDon.DANG_GIAO,
                new TienMat(2500000),
                2160000
        );
        kho.luuDonHang(don);

        Path tep = tempDir.resolve("dulieu/kho.dat");
        kho.luuTep(tep.toString());

        assertTrue(Files.exists(tep));

        KhoDuLieu daNap = KhoDuLieu.napTep(tep.toString());
        assertNotNull(daNap);

        SanPham sp = daNap.timSanPham("SP01").orElseThrow();
        assertEquals("Ban phim co", sp.getTen());
        assertEquals(1200000, sp.getGia());
        assertEquals(10, sp.getTonKho());

        MaGiamGia mgg = daNap.timMaGiamGia("GIAM10").orElseThrow();
        assertEquals(10, mgg.phanTramGiam());
        assertTrue(mgg.conHieuLuc());

        DonHang donNap = daNap.timDonHang("DH01").orElseThrow();
        assertEquals("KH01", donNap.maKhach());
        assertEquals(TrangThaiDon.DANG_GIAO, donNap.trangThai());
        assertEquals(2160000, donNap.tongTien());
        assertEquals(1, donNap.danhSachMuc().size());
    }

    @Test
    void napTepChuaTonTaiKhiChayLanDauTraVeKhoRong() throws Exception {
        Path tepChuaTonTai = tempDir.resolve("chua-ton-tai.dat");

        KhoDuLieu daNap = KhoDuLieu.napTep(tepChuaTonTai.toString());

        assertNotNull(daNap);
        assertTrue(daNap.layTatCaDonHang().isEmpty());
        assertTrue(daNap.timSanPham("SP01").isEmpty());
    }

    @Test
    void napTepHongHoacLechSerialVersionUidNemNgoaiLe() throws Exception {
        Path tepHong = tempDir.resolve("hong.dat");
        Files.writeString(tepHong, "du lieu khong phai object stream", StandardCharsets.UTF_8);
        assertThrows(DonHangException.class, () -> KhoDuLieu.napTep(tepHong.toString()));

        Path tepSaiKieu = tempDir.resolve("sai-kieu.dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(tepSaiKieu))) {
            oos.writeObject("khong phai KhoDuLieu");
        }
        assertThrows(DonHangException.class, () -> KhoDuLieu.napTep(tepSaiKieu.toString()));

        Path tepLechUid = tempDir.resolve("lech-uid.dat");
        byte[] bytes = taoDuLieuDaTuanTu(new KhoDuLieu());
        byte[] tenLop = KhoDuLieu.class.getName().getBytes(StandardCharsets.UTF_8);
        int viTri = timViTri(bytes, tenLop);
        assertTrue(viTri >= 0);
        // 8 byte ngay sau ten lop la serialVersionUID; doi byte cuoi tu 1 thanh 2 de mo phong lech UID
        bytes[viTri + tenLop.length + 7] = 2;
        Files.write(tepLechUid, bytes);
        assertThrows(DonHangException.class, () -> KhoDuLieu.napTep(tepLechUid.toString()));
    }

    @Test
    void loiIoKhiDocHoacGhiVaDuongDanRongNemNgoaiLe() throws Exception {
        KhoDuLieu kho = new KhoDuLieu();

        assertThrows(DonHangException.class, () -> kho.luuTep(null));
        assertThrows(DonHangException.class, () -> kho.luuTep("   "));
        assertThrows(DonHangException.class, () -> KhoDuLieu.napTep(null));
        assertThrows(DonHangException.class, () -> KhoDuLieu.napTep("   "));

        String thuMuc = tempDir.toString();
        assertThrows(DonHangException.class, () -> kho.luuTep(thuMuc));
        assertThrows(DonHangException.class, () -> KhoDuLieu.napTep(thuMuc));
    }

    private static byte[] taoDuLieuDaTuanTu(KhoDuLieu kho) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(kho);
        }
        return baos.toByteArray();
    }

    private static int timViTri(byte[] nguon, byte[] mau) {
        for (int i = 0; i <= nguon.length - mau.length; i++) {
            boolean khop = true;
            for (int j = 0; j < mau.length; j++) {
                if (nguon[i + j] != mau[j]) {
                    khop = false;
                    break;
                }
            }
            if (khop) {
                return i;
            }
        }
        return -1;
    }
}
