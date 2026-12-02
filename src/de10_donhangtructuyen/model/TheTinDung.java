package de10_donhangtructuyen.model;

// Phục vụ chức năng F04 (thanh toán thẻ tín dụng)
public record TheTinDung(String soTheCuoi) implements PhuongThucThanhToan {
    private static final long serialVersionUID = 1L;

    public TheTinDung {
        if (soTheCuoi == null || !soTheCuoi.trim().matches("\\d{4}")) {
            throw new IllegalArgumentException("So the cuoi phai gom dung 4 chu so");
        }
        soTheCuoi = soTheCuoi.trim();
    }

    @Override
    public String moTa() {
        return "The tin dung: ****" + soTheCuoi;
    }
}
