package de10_donhangtructuyen.model;

// Phục vụ chức năng F05, F09 (trạng thái đơn hàng và kiểm chuyển hợp lệ)
public enum TrangThaiDon {
    CHO_XAC_NHAN,
    DANG_GIAO,
    DA_GIAO,
    DA_HUY;

    public boolean coTheChuyenSang(TrangThaiDon moi) {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
