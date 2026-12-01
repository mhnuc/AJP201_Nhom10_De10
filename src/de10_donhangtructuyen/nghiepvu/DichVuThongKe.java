package de10_donhangtructuyen.nghiepvu;

import de10_donhangtructuyen.luutru.KhoDuLieu;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

// Phục vụ chức năng F10, F12 (thống kê doanh thu và sản phẩm bán chạy bằng Streams)
public class DichVuThongKe {
    private KhoDuLieu khoDuLieu;

    public DichVuThongKe(KhoDuLieu khoDuLieu) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Map<LocalDate, Double> doanhThuTheoNgay() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Map<String, Double> doanhThuTheoSanPham() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public Optional<String> sanPhamBanChayTuan(LocalDate ngayBatDauTuan) {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
