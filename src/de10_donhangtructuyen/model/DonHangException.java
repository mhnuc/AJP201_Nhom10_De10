package de10_donhangtructuyen.model;

// Phục vụ chức năng F01, F05, F06, F11 (kiểu báo lỗi nghiệp vụ dùng chung)
public class DonHangException extends Exception {
    private static final long serialVersionUID = 1L;

    public DonHangException(String thongDiep) {
        super(thongDiep);
    }

    public DonHangException(String thongDiep, Throwable nguyenNhan) {
        super(thongDiep, nguyenNhan);
    }
}
