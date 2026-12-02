package de10_donhangtructuyen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.mang.TcpClient;
import de10_donhangtructuyen.mang.TcpServer;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.io.BufferedReader;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.ServerSocket;
import java.net.Socket;
import org.junit.jupiter.api.Test;

// Kiểm thử TDD cho chức năng F08: Máy khách TCP gửi lệnh và nhận phản hồi
public class TcpClientTest {

    @Test
    void guiNhieuLenhVaBoQuaDongTrongQuaTcpServer() throws Exception {
        KhoDuLieu kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim", 100000, 5));
        CuaHangService service = new CuaHangService(kho);

        TcpServer server = new TcpServer(0, 2, service, null);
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

        try {
            TcpClient client = new TcpClient("localhost", cong);
            String kichBan = "\n   \nGIO THEM KH01 SP01 2\nDAT KH01 - TIENMAT:200000\nTHOAT\n";
            StringWriter boDemOut = new StringWriter();
            client.chayVoiLuong(
                    new BufferedReader(new StringReader(kichBan)),
                    new PrintWriter(boDemOut, true));

            String ketQua = boDemOut.toString();
            assertTrue(ketQua.contains("OK|Da them SP01 x2"));
            assertTrue(ketQua.contains("OK|DH-"));
            assertTrue(ketQua.contains("OK|Tam biet"));

            String donLe = client.guiMotLenh("TRANGTHAI DH-1");
            assertEquals("OK|DH-1|CHO_XAC_NHAN", donLe);
        } finally {
            server.dung();
            luongServer.join(2000);
        }
    }

    @Test
    void mayChuChuaKhoiDongHoacMatKetNoiGiuaChungNemNgoaiLe() throws Exception {
        int congTrong;
        try (ServerSocket ss = new ServerSocket(0)) {
            congTrong = ss.getLocalPort();
        }
        TcpClient clientKhongCoServer = new TcpClient("localhost", congTrong);
        assertThrows(DonHangException.class, () -> clientKhongCoServer.guiMotLenh("GIO XEM KH01"));

        // Server giả lập đóng ngay sau khi accept
        try (ServerSocket serverDongNgay = new ServerSocket(0)) {
            int congDong = serverDongNgay.getLocalPort();
            Thread chapNhanRoiDong = new Thread(() -> {
                try (Socket s = serverDongNgay.accept()) {
                    // Đóng ngay lập tức để giả lập rớt mạng giữa chừng
                } catch (Exception ignored) {
                }
            });
            chapNhanRoiDong.start();

            TcpClient clientMatKetNoi = new TcpClient("localhost", congDong);
            assertThrows(DonHangException.class, () -> clientMatKetNoi.guiMotLenh("GIO XEM KH01"));
            chapNhanRoiDong.join(2000);
        }
    }

    @Test
    void thamSoKhoiTaoHoacLenhRongKhongHopLeNemNgoaiLe() {
        assertThrows(IllegalArgumentException.class, () -> new TcpClient("", 5000));
        assertThrows(IllegalArgumentException.class, () -> new TcpClient(null, 5000));
        assertThrows(IllegalArgumentException.class, () -> new TcpClient("localhost", 0));
        assertThrows(IllegalArgumentException.class, () -> new TcpClient("localhost", 70000));

        TcpClient client = new TcpClient("localhost", 5000);
        assertThrows(DonHangException.class, () -> client.guiMotLenh(""));
        assertThrows(DonHangException.class, () -> client.guiMotLenh(null));
    }
}
