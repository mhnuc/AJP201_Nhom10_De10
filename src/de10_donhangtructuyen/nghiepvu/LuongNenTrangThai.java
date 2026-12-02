package de10_donhangtructuyen.nghiepvu;

import de10_donhangtructuyen.model.DonHangException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// Phục vụ chức năng F09 (luồng nền tự động chuyển trạng thái đơn theo thời gian)
public class LuongNenTrangThai implements Runnable {
    private final CuaHangService service;
    private final long chuKyMs;
    private volatile boolean dangChay;
    private ScheduledExecutorService boLapLich;

    public LuongNenTrangThai(CuaHangService service, long chuKyMs) {
        if (service == null) {
            throw new IllegalArgumentException("CuaHangService khong duoc null");
        }
        if (chuKyMs <= 0) {
            throw new IllegalArgumentException("Chu ky chay phai lon hon 0");
        }
        this.service = service;
        this.chuKyMs = chuKyMs;
        this.dangChay = false;
    }

    public synchronized void batDau() {
        if (dangChay) {
            return;
        }
        dangChay = true;
        boLapLich = Executors.newSingleThreadScheduledExecutor();
        boLapLich.scheduleAtFixedRate(this, chuKyMs, chuKyMs, TimeUnit.MILLISECONDS);
    }

    @Override
    public void run() {
        if (!dangChay) {
            return;
        }
        try {
            service.capNhatTrangThaiTuDong();
        } catch (DonHangException e) {
            System.err.println("Loi luong nen cap nhat trang thai: " + e.getMessage());
        }
    }

    public synchronized void dung() {
        dangChay = false;
        if (boLapLich != null) {
            boLapLich.shutdownNow();
        }
    }

    public boolean daDung() {
        return !dangChay && (boLapLich == null || boLapLich.isShutdown());
    }
}
