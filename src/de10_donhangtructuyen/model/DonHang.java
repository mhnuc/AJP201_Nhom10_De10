package de10_donhangtructuyen.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

// Phục vụ chức năng F05, F06, F10, F12 (thông tin đơn hàng)
public record DonHang(
        String maDon,
        String maKhach,
        List<MucGioHang> danhSachMuc,
        LocalDateTime ngayTao,
        TrangThaiDon trangThai,
        PhuongThucThanhToan thanhToan,
        double tongTien
) implements Serializable {
    private static final long serialVersionUID = 1L;
}
