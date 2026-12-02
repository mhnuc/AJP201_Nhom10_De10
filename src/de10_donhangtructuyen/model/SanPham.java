package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F01, F06 (thông tin sản phẩm và đồng bộ tồn kho)
public class SanPham implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String maSp;
    private final String ten;
    private final double gia;
    private int tonKho;

    public SanPham(String maSp, String ten, double gia, int tonKho) throws DonHangException {
        if (maSp == null || maSp.isBlank()) {
            throw new DonHangException("Ma san pham khong duoc rong");
        }
        if (ten == null || ten.isBlank()) {
            throw new DonHangException("Ten san pham khong duoc rong");
        }
        if (gia < 0) {
            throw new DonHangException("Gia san pham khong duoc am");
        }
        if (tonKho < 0) {
            throw new DonHangException("Ton kho khong duoc am");
        }
        this.maSp = maSp.trim();
        this.ten = ten.trim();
        this.gia = gia;
        this.tonKho = tonKho;
    }

    public String getMaSp() {
        return maSp;
    }

    public String getTen() {
        return ten;
    }

    public double getGia() {
        return gia;
    }

    public synchronized int getTonKho() {
        return tonKho;
    }

    public synchronized void truTon(int soLuong) throws DonHangException {
        if (soLuong <= 0) {
            throw new DonHangException("So luong tru phai lon hon 0");
        }
        if (soLuong > tonKho) {
            throw new DonHangException("Ton kho khong du cho san pham: " + maSp);
        }
        tonKho -= soLuong;
    }

    public synchronized void congTon(int soLuong) throws DonHangException {
        if (soLuong <= 0) {
            throw new DonHangException("So luong cong phai lon hon 0");
        }
        tonKho += soLuong;
    }
}
