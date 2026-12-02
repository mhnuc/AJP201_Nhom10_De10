package de10_donhangtructuyen.model;

// Phục vụ chức năng F05, F09 (trạng thái đơn hàng và kiểm chuyển hợp lệ)
public enum TrangThaiDon {
    CHO_XAC_NHAN("Cho xac nhan"),
    DANG_GIAO("Dang giao"),
    DA_GIAO("Da giao"),
    DA_HUY("Da huy");

    private final String moTa;

    TrangThaiDon(String moTa) {
        this.moTa = moTa;
    }

    public String getMoTa() {
        return moTa;
    }

    public boolean coTheChuyenSang(TrangThaiDon moi) {
        if (moi == null || moi == this) {
            return false;
        }
        return switch (this) {
            case CHO_XAC_NHAN -> moi == DANG_GIAO || moi == DA_HUY;
            case DANG_GIAO -> moi == DA_GIAO;
            case DA_GIAO, DA_HUY -> false;
        };
    }
}
