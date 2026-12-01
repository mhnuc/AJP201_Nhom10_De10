package de10_donhangtructuyen.model;

// Phục vụ chức năng F04 (thanh toán thẻ tín dụng)
public record TheTinDung(String soTheCuoi) implements PhuongThucThanhToan {
    private static final long serialVersionUID = 1L;

    @Override
    public String moTa() {
        throw new UnsupportedOperationException("Chua cai dat");
    }
}
