package de10_donhangtructuyen.nghiepvu;

// Phục vụ chức năng F09 (luồng nền tự động chuyển trạng thái đơn theo thời gian)
public class LuongNenTrangThai implements Runnable {
    private CuaHangService service;
    private long chuKyMs;
    private volatile boolean dangChay;

    public LuongNenTrangThai(CuaHangService service, long chuKyMs) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public void dung() {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
