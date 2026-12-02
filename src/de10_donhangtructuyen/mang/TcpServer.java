package de10_donhangtructuyen.mang;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.MaGiamGia;
import de10_donhangtructuyen.model.SanPham;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import de10_donhangtructuyen.nghiepvu.LuongNenTrangThai;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Phục vụ chức năng F07 (máy chủ TCP đa luồng lắng nghe kết nối từ nhiều máy khách)
public class TcpServer {
    private final int cong;
    private final ExecutorService pool;
    private final CuaHangService service;
    private final LuongNenTrangThai luongNen;
    private volatile boolean dangChay;
    private volatile ServerSocket serverSocket;

    public TcpServer(int cong, int soLuongToiDa, CuaHangService service, LuongNenTrangThai luongNen) {
        if (cong < 0 || cong > 65535) {
            throw new IllegalArgumentException("Cong khong hop le: " + cong);
        }
        if (soLuongToiDa <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0");
        }
        this.cong = cong;
        this.pool = Executors.newFixedThreadPool(soLuongToiDa);
        this.service = Objects.requireNonNull(service, "Cua hang service khong duoc null");
        this.luongNen = luongNen;
        this.dangChay = false;
    }

    public void khoiDong() {
        dangChay = true;
        if (luongNen != null) {
            luongNen.batDau();
        }
        try (ServerSocket ss = new ServerSocket(cong)) {
            this.serverSocket = ss;
            System.out.println("May chu don hang dang lang nghe tai cong " + ss.getLocalPort());
            while (dangChay) {
                try {
                    Socket client = ss.accept();
                    pool.submit(new ClientHandler(client, service));
                } catch (IOException e) {
                    if (dangChay) {
                        System.err.println("Loi accept ket noi: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Khong the mo ServerSocket: " + e.getMessage());
        } finally {
            dung();
        }
    }

    public int getCongThucTe() {
        ServerSocket ss = this.serverSocket;
        return ss != null ? ss.getLocalPort() : -1;
    }

    public void dung() {
        dangChay = false;
        ServerSocket ss = this.serverSocket;
        if (ss != null && !ss.isClosed()) {
            try {
                ss.close();
            } catch (IOException ignored) {
            }
        }
        if (luongNen != null) {
            luongNen.dung();
        }
        pool.shutdown();
    }

    public static void main(String[] args) throws DonHangException {
        int cong = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        KhoDuLieu kho = new KhoDuLieu();
        kho.themSanPham(new SanPham("SP01", "Ban phim co", 1200000, 10));
        kho.themSanPham(new SanPham("SP02", "Chuot khong day", 350000, 15));
        kho.themMaGiamGia(new MaGiamGia("GIAM10", 10.0, true));

        CuaHangService service = new CuaHangService(kho);
        LuongNenTrangThai luongNen = new LuongNenTrangThai(service, 10000);
        TcpServer server = new TcpServer(cong, 20, service, luongNen);
        server.khoiDong();
    }
}
