package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.ChuyenKhoan;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.model.TienMat;
import de10_donhangtructuyen.model.TrangThaiDon;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F06: Đặt đơn đồng thời & trừ tồn kho an toàn luồng (DAT)
public class DatDonDongThoiTest {

    private KhoDuLieu kho;
    private CuaHangService service;

    @BeforeEach
    void chuanBi() throws DonHangException {
        kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim", 100000, 10));
        kho.themSanPham(new SanPham("SP02", "Chuot", 50000, 5));
        kho.themMaGiamGia(new MaGiamGia("GIAM10", 10.0, true));
        service = new CuaHangService(kho);
    }

    @Test
    void datDonHopLeCoMaGiamGiaTruTonVaXoaTrangGio() throws DonHangException {
        service.themVaoGio("KH01", "SP01", 2);
        service.themVaoGio("KH01", "SP02", 1);

        DonHang don = service.datDon("KH01", "GIAM10", new ChuyenKhoan("123456"));

        assertEquals("KH01", don.maKhach());
        assertEquals(TrangThaiDon.CHO_XAC_NHAN, don.trangThai());
        assertEquals(225000.0, don.tongTien());
        assertEquals(8, kho.timSanPham("SP01").orElseThrow().getTonKho());
        assertEquals(4, kho.timSanPham("SP02").orElseThrow().getTonKho());
        assertTrue(service.xemGio("KH01").getDanhSachMuc().isEmpty());
        assertTrue(kho.timDonHang(don.maDon()).isPresent());
    }

    @Test
    void nhieuKhachDatCungLucKhiTonChiDuChoMotHoacVaiDonKhongLamAmTon() throws Exception {
        KhoDuLieu khoGioiHan = new KhoDuLieu();
        khoGioiHan.themSanPham(new SanPham("SP_HOT", "San pham hot", 100000, 3));
        CuaHangService svc = new CuaHangService(khoGioiHan);

        int soKhach = 10;
        for (int i = 0; i < soKhach; i++) {
            svc.themVaoGio("KH" + i, "SP_HOT", 1);
        }

        ExecutorService pool = Executors.newFixedThreadPool(soKhach);
        CountDownLatch sanSang = new CountDownLatch(1);
        List<Callable<Boolean>> tacVus = new ArrayList<>();
        for (int i = 0; i < soKhach; i++) {
            final String maKhach = "KH" + i;
            tacVus.add(() -> {
                sanSang.await();
                try {
                    svc.datDon(maKhach, null, new TienMat(100000));
                    return true;
                } catch (DonHangException e) {
                    return false;
                }
            });
        }

        List<Future<Boolean>> ketQuas = new ArrayList<>();
        for (Callable<Boolean> tv : tacVus) {
            ketQuas.add(pool.submit(tv));
        }
        sanSang.countDown();

        int thanhCong = 0;
        for (Future<Boolean> f : ketQuas) {
            if (f.get()) {
                thanhCong++;
            }
        }
        pool.shutdown();

        assertEquals(3, thanhCong);
        assertEquals(0, khoGioiHan.timSanPham("SP_HOT").orElseThrow().getTonKho());
        assertEquals(3, khoGioiHan.layTatCaDonHang().size());
    }

    @Test
    void gioRongHoacChuaCoGioKhongTheDatDon() throws DonHangException {
        assertThrows(DonHangException.class,
                () -> service.datDon("CHUA_CO", null, new ChuyenKhoan("123")));

        service.xemGio("KH_RONG");
        assertThrows(DonHangException.class,
                () -> service.datDon("KH_RONG", null, new ChuyenKhoan("123")));
    }

    @Test
    void donNhieuSanPhamMotSanPhamThieuTonKhongTruTonSanPhamConLai() throws DonHangException {
        service.themVaoGio("KH01", "SP01", 2);
        service.themVaoGio("KH01", "SP02", 5);
        // Khách khác mua hết SP02 trước khi KH01 bấm đặt
        service.themVaoGio("KH02", "SP02", 5);
        service.datDon("KH02", null, new ChuyenKhoan("999"));

        assertThrows(DonHangException.class,
                () -> service.datDon("KH01", null, new ChuyenKhoan("123")));
        assertEquals(10, kho.timSanPham("SP01").orElseThrow().getTonKho());
        assertEquals(0, kho.timSanPham("SP02").orElseThrow().getTonKho());
    }

    @Test
    void thanhToanSaiHoacMaKhachRongKhongTruTonVaGiuNguyenGio() throws DonHangException {
        service.themVaoGio("KH01", "SP01", 2);

        assertThrows(DonHangException.class, () -> service.datDon("KH01", null, null));
        assertThrows(DonHangException.class,
                () -> service.datDon("KH01", null, new TienMat(100000)));
        assertThrows(DonHangException.class,
                () -> service.datDon("", null, new ChuyenKhoan("123")));
        assertThrows(DonHangException.class,
                () -> service.datDon(null, null, new ChuyenKhoan("123")));

        assertEquals(10, kho.timSanPham("SP01").orElseThrow().getTonKho());
        assertEquals(1, service.xemGio("KH01").getDanhSachMuc().size());
    }
}
