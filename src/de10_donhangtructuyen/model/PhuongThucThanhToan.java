package de10_donhangtructuyen.model;

import java.io.Serializable;

// Phục vụ chức năng F04 (phương thức thanh toán dùng sealed interface)
public sealed interface PhuongThucThanhToan extends Serializable
        permits TienMat, ChuyenKhoan, TheTinDung {
    String moTa();
}
