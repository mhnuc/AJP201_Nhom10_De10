package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F01, F06 (thông tin sản phẩm và đồng bộ tồn kho)
public class SanPham implements Serializable {
    private static final long serialVersionUID = 1L;

    private String maSp;
    private String ten;
    private double gia;
    private int tonKho;

    public SanPham(String maSp, String ten, double gia, int tonKho) {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public String getMaSp() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public String getTen() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public double getGia() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public synchronized int getTonKho() {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public synchronized void truTon(int soLuong) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }

    public synchronized void congTon(int soLuong) throws DonHangException {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
