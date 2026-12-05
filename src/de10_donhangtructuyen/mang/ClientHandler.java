package de10_donhangtructuyen.mang;

import de10_donhangtructuyen.model.ChuyenKhoan;
import de10_donhangtructuyen.model.DonHang;
import de10_donhangtructuyen.model.DonHangException;
import de10_donhangtructuyen.model.GioHang;
import de10_donhangtructuyen.model.PhuongThucThanhToan;
import de10_donhangtructuyen.model.TheTinDung;
import de10_donhangtructuyen.model.TienMat;
import de10_donhangtructuyen.model.TrangThaiDon;
import de10_donhangtructuyen.nghiepvu.CuaHangService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Objects;
import java.util.stream.Collectors;

// Phục vụ chức năng F07 (xử lý giao thức lệnh GIO, DAT, TRANGTHAI cho một kết nối khách)
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final CuaHangService service;

    public ClientHandler(Socket socket, CuaHangService service) {
        this.socket = socket;
        this.service = Objects.requireNonNull(service, "Cua hang service khong duoc null");
    }

    @Override
    public void run() {
        if (socket == null) {
            return;
        }
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            String diaChiKhach = s.getRemoteSocketAddress() != null
                    ? s.getRemoteSocketAddress().toString()
                    : "khach";
            System.out.println("[Server] Ket noi moi: " + diaChiKhach);
            String dong;
            while ((dong = in.readLine()) != null) {
                String phanHoi = xuLyLenh(dong);
                System.out.println("[Server] " + diaChiKhach + " | " + dong + " -> " + phanHoi);
                out.println(phanHoi);
                if ("THOAT".equalsIgnoreCase(dong.trim())) {
                    break;
                }
            }
            System.out.println("[Server] Dong ket noi: " + diaChiKhach);
        } catch (IOException e) {
            System.err.println("Loi ket noi khach: " + e.getMessage());
        }
    }

    public String xuLyLenh(String dongLenh) {
        if (dongLenh == null || dongLenh.isBlank()) {
            return "LOI|Lenh khong duoc rong";
        }
        String[] phan = dongLenh.trim().split("\\s+");
        String lenh = phan[0].toUpperCase();
        try {
            return switch (lenh) {
                case "GIO" -> xuLyGio(phan);
                case "DAT" -> xuLyDat(phan);
                case "TRANGTHAI" -> xuLyTrangThai(phan);
                case "THOAT" -> "OK|Tam biet";
                default -> "LOI|Lenh khong ho tro: " + lenh;
            };
        } catch (DonHangException | IllegalArgumentException e) {
            return "LOI|" + e.getMessage();
        }
    }

    private String xuLyGio(String[] phan) throws DonHangException {
        if (phan.length < 3) {
            return "LOI|Cu phap: GIO THEM/XEM/XOA ...";
        }
        String hanhDong = phan[1].toUpperCase();
        String maKhach = phan[2];
        return switch (hanhDong) {
            case "THEM" -> {
                if (phan.length != 5) {
                    yield "LOI|Cu phap: GIO THEM <maKhach> <maSp> <soLuong>";
                }
                int soLuong = Integer.parseInt(phan[4]);
                service.themVaoGio(maKhach, phan[3], soLuong);
                yield "OK|Da them " + phan[3] + " x" + soLuong;
            }
            case "XEM" -> {
                GioHang gio = service.xemGio(maKhach);
                String danhSach = gio.getDanhSachMuc().stream()
                        .map(m -> m.maSp() + "x" + m.soLuong())
                        .collect(Collectors.joining(", "));
                yield "OK|[" + danhSach + "]|TamTinh=" + gio.tinhTamTinh();
            }
            case "XOA" -> {
                if (phan.length != 4) {
                    yield "LOI|Cu phap: GIO XOA <maKhach> <maSp>";
                }
                service.xoaKhoiGio(maKhach, phan[3]);
                yield "OK|Da xoa " + phan[3];
            }
            default -> "LOI|Hanh dong gio khong hop le: " + hanhDong;
        };
    }

    private String xuLyDat(String[] phan) throws DonHangException {
        if (phan.length != 4) {
            return "LOI|Cu phap: DAT <maKhach> <maGiam|-> <PHUONG_THUC:giaTri>";
        }
        String maKhach = phan[1];
        String maGiam = "-".equals(phan[2]) ? null : phan[2];
        PhuongThucThanhToan pt = phanTichThanhToan(phan[3]);
        DonHang don = service.datDon(maKhach, maGiam, pt);
        return "OK|" + don.maDon() + "|" + don.tongTien();
    }

    private String xuLyTrangThai(String[] phan) throws DonHangException {
        if (phan.length != 2) {
            return "LOI|Cu phap: TRANGTHAI <maDon>";
        }
        TrangThaiDon trangThai = service.xemTrangThai(phan[1]);
        return "OK|" + phan[1] + "|" + trangThai.name();
    }

    private PhuongThucThanhToan phanTichThanhToan(String chuoi) throws DonHangException {
        int viTri = chuoi.indexOf(':');
        if (viTri <= 0 || viTri == chuoi.length() - 1) {
            throw new DonHangException("Dinh dang thanh toan khong hop le: " + chuoi);
        }
        String loai = chuoi.substring(0, viTri).toUpperCase();
        String giaTri = chuoi.substring(viTri + 1);
        return switch (loai) {
            case "TIENMAT" -> new TienMat(Double.parseDouble(giaTri));
            case "CHUYENKHOAN" -> new ChuyenKhoan(giaTri);
            case "THETINDUNG" -> new TheTinDung(giaTri);
            default -> throw new DonHangException("Phuong thuc thanh toan khong ho tro: " + loai);
        };
    }
}
