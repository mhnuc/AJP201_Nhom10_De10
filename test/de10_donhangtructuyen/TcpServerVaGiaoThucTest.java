package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.mang.ClientHandler;
import de10_donhangtructuyen.mang.TcpServer;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F07: Máy chủ TCP đa luồng & giao thức lệnh (GIO, DAT, TRANGTHAI)
public class TcpServerVaGiaoThucTest {

    private KhoDuLieu kho;
    private CuaHangService service;

    @BeforeEach
    void chuanBi() throws DonHangException {
        kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim", 100000, 5));
        kho.themSanPham(new SanPham("SP02", "Chuot", 50000, 3));
        kho.themMaGiamGia(new MaGiamGia("GIAM10", 10.0, true));
        service = new CuaHangService(kho);
    }

    @Test
    void xuLyLenhGioDatVaTrangThaiDungGiaoThuc() {
        ClientHandler handler = new ClientHandler(null, service);

        assertTrue(handler.xuLyLenh("GIO THEM KH01 SP01 2").startsWith("OK|"));
        assertTrue(handler.xuLyLenh("GIO XEM KH01").contains("SP01"));

        String phanHoiDat = handler.xuLyLenh("DAT KH01 GIAM10 TIENMAT:200000");
        assertTrue(phanHoiDat.startsWith("OK|DH-"));
        String maDon = phanHoiDat.split("\\|")[1];

        String phanHoiTrangThai = handler.xuLyLenh("TRANGTHAI " + maDon);
        assertEquals("OK|" + maDon + "|CHO_XAC_NHAN", phanHoiTrangThai);
    }

    @Test
    void lenhSaiCuPhapThieuThamSoHoacRongTraVeLoi() {
        ClientHandler handler = new ClientHandler(null, service);

        assertTrue(handler.xuLyLenh(null).startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("   ").startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("LENH_LA").startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("GIO THEM KH01").startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("GIO THEM KH01 SP01 abc").startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("DAT KH01").startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("DAT KH01 - SAI_PT:100").startsWith("LOI|"));
        assertTrue(handler.xuLyLenh("TRANGTHAI").startsWith("LOI|"));
    }

    @Test
    void mayChuTcpPhucVuNhieuMayKhachDongThoiVaChiuDuocNgatKetNoiDotNgot() throws Exception {
        TcpServer server = new TcpServer(0, 4, service, null);
        Thread luongServer = new Thread(server::khoiDong);
        luongServer.start();

        int cong = 0;
        for (int i = 0; i < 50; i++) {
            cong = server.getCongThucTe();
            if (cong > 0) {
                break;
            }
            Thread.sleep(20);
        }
        assertTrue(cong > 0);
        final int congKetNoi = cong;

        try {
            // Client ngắt kết nối đột ngột
            try (Socket dotNgot = new Socket("localhost", congKetNoi)) {
                // Đóng ngay không gửi THOAT
            }

            // Hai client kết nối đồng thời
            ExecutorService khachPool = Executors.newFixedThreadPool(2);
            Callable<String> khach1 = () -> {
                try (Socket s = new Socket("localhost", congKetNoi);
                     BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                     PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
                    out.println("GIO THEM KH1 SP01 1");
                    String r1 = in.readLine();
                    out.println("DAT KH1 - CHUYENKHOAN:111222");
                    String r2 = in.readLine();
                    return r1 + ";" + r2;
                }
            };
            Callable<String> khach2 = () -> {
                try (Socket s = new Socket("localhost", congKetNoi);
                     BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                     PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
                    out.println("GIO THEM KH2 SP02 1");
                    String r1 = in.readLine();
                    out.println("DAT KH2 - THETINDUNG:4321");
                    String r2 = in.readLine();
                    return r1 + ";" + r2;
                }
            };

            Future<String> f1 = khachPool.submit(khach1);
            Future<String> f2 = khachPool.submit(khach2);
            assertTrue(f1.get().contains("OK|DH-"));
            assertTrue(f2.get().contains("OK|DH-"));
            khachPool.shutdown();
        } finally {
            server.dung();
            luongServer.join(2000);
        }
    }
}
