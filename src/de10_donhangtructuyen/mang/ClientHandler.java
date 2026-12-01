package de10_donhangtructuyen.mang;

import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.net.Socket;

// Phục vụ chức năng F07 (xử lý giao thức lệnh GIO, DAT, TRANGTHAI cho một kết nối khách)
public class ClientHandler implements Runnable {
    private Socket socket;
    private CuaHangService service;

    public ClientHandler(Socket socket, CuaHangService service) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public String xuLyLenh(String dongLenh) {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
