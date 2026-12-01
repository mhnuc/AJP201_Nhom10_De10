package de10_donhangtructuyen.mang;

import de10_donhangtructuyen.nghiepvu.CuaHangService;
import de10_donhangtructuyen.nghiepvu.LuongNenTrangThai;
import java.util.concurrent.ExecutorService;

// Phục vụ chức năng F07 (máy chủ TCP đa luồng lắng nghe kết nối từ nhiều máy khách)
public class TcpServer {
    private int cong;
    private ExecutorService pool;
    private CuaHangService service;
    private LuongNenTrangThai luongNen;

    public TcpServer(int cong, int soLuongToiDa, CuaHangService service, LuongNenTrangThai luongNen) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void khoiDong() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void dung() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public static void main(String[] args) {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
