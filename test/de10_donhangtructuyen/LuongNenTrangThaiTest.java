package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.ChuyenKhoan;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.model.TrangThaiDon;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import de10_donhangtructuyen.nghiepvu.LuongNenTrangThai;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F09: Luồng nền tự động chuyển trạng thái đơn theo thời gian
public class LuongNenTrangThaiTest {

    private KhoDuLieu kho;
    private CuaHangService service;

    @BeforeEach
    void chuanBi() throws DonHangException {
        kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim", 100000, 10));
        service = new CuaHangService(kho);
    }

    @Test
    void capNhatTuDongChuyenTrangThaiDungThuTuVaBoQuaDonDaHuyDaGiao() throws DonHangException {
        service.themVaoGio("KH01", "SP01", 1);
        DonHang donChay = service.datDon("KH01", null, new ChuyenKhoan("111"));

        service.themVaoGio("KH02", "SP01", 1);
        DonHang donHuy = service.datDon("KH02", null, new ChuyenKhoan("222"));
        service.chuyenTrangThai(donHuy.maDon(), TrangThaiDon.DA_HUY);

        service.capNhatTrangThaiTuDong();
        assertEquals(TrangThaiDon.DANG_GIAO, service.xemTrangThai(donChay.maDon()));
        assertEquals(TrangThaiDon.DA_HUY, service.xemTrangThai(donHuy.maDon()));

        service.capNhatTrangThaiTuDong();
        assertEquals(TrangThaiDon.DA_GIAO, service.xemTrangThai(donChay.maDon()));
        assertEquals(TrangThaiDon.DA_HUY, service.xemTrangThai(donHuy.maDon()));

        // Chạy thêm lần nữa vẫn giữ nguyên trạng thái kết thúc
        service.capNhatTrangThaiTuDong();
        assertEquals(TrangThaiDon.DA_GIAO, service.xemTrangThai(donChay.maDon()));
        assertEquals(TrangThaiDon.DA_HUY, service.xemTrangThai(donHuy.maDon()));
    }

    @Test
    void luongNenChayDinhKyAnToanKhiDocDongThoiVaDungSach() throws Exception {
        service.themVaoGio("KH01", "SP01", 1);
        DonHang don = service.datDon("KH01", null, new ChuyenKhoan("111"));

        LuongNenTrangThai luongNen = new LuongNenTrangThai(service, 30);
        luongNen.batDau();

        ExecutorService docPool = Executors.newFixedThreadPool(3);
        List<Future<TrangThaiDon>> docKetQuas = new ArrayList<>();
        Callable<TrangThaiDon> tacVuDoc = () -> {
            TrangThaiDon cuoi = null;
            for (int i = 0; i < 10; i++) {
                cuoi = service.xemTrangThai(don.maDon());
                Thread.sleep(10);
            }
            return cuoi;
        };
        for (int i = 0; i < 3; i++) {
            docKetQuas.add(docPool.submit(tacVuDoc));
        }

        // Chờ đủ 2 chu kỳ để đơn chuyển sang DA_GIAO
        for (int i = 0; i < 40; i++) {
            if (service.xemTrangThai(don.maDon()) == TrangThaiDon.DA_GIAO) {
                break;
            }
            Thread.sleep(20);
        }

        for (Future<TrangThaiDon> f : docKetQuas) {
            assertTrue(f.get() != null);
        }
        docPool.shutdown();

        assertEquals(TrangThaiDon.DA_GIAO, service.xemTrangThai(don.maDon()));
        luongNen.dung();
        assertTrue(luongNen.daDung());
    }

    @Test
    void thamSoKhoiTaoLuongNenKhongHopLeNemNgoaiLe() {
        assertThrows(IllegalArgumentException.class, () -> new LuongNenTrangThai(null, 100));
        assertThrows(IllegalArgumentException.class, () -> new LuongNenTrangThai(service, 0));
        assertThrows(IllegalArgumentException.class, () -> new LuongNenTrangThai(service, -50));
    }
}
