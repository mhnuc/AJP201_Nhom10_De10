package de10_donhangtructuyen.mang;

import de10_donhangtructuyen.model.DonHangException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Phục vụ chức năng F08 (máy khách TCP gửi lệnh và nhận phản hồi từ máy chủ)
public class TcpClient {
    private final String host;
    private final int cong;

    public TcpClient(String host, int cong) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Dia chi may chu khong duoc rong");
        }
        if (cong < 1 || cong > 65535) {
            throw new IllegalArgumentException("Cong ket noi khong hop le: " + cong);
        }
        this.host = host.trim();
        this.cong = cong;
    }

    public String guiMotLenh(String lenh) throws DonHangException {
        if (lenh == null || lenh.isBlank()) {
            throw new DonHangException("Lenh gui di khong duoc rong");
        }
        try (Socket socket = new Socket(host, cong);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(lenh.trim());
            String phanHoi = in.readLine();
            if (phanHoi == null) {
                throw new DonHangException("Mat ket noi voi may chu");
            }
            return phanHoi;
        } catch (IOException e) {
            throw new DonHangException("Khong the ket noi toi may chu: " + e.getMessage());
        }
    }

    public void chayVoiLuong(BufferedReader dauVao, PrintWriter dauRa) throws DonHangException {
        try (Socket socket = new Socket(host, cong);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            String dong;
            while ((dong = dauVao.readLine()) != null) {
                if (dong.isBlank()) {
                    continue;
                }
                String lenh = dong.trim();
                out.println(lenh);
                String phanHoi = in.readLine();
                if (phanHoi == null) {
                    throw new DonHangException("Mat ket noi voi may chu");
                }
                dauRa.println(phanHoi);
                if ("THOAT".equalsIgnoreCase(lenh)) {
                    break;
                }
            }
        } catch (IOException e) {
            throw new DonHangException("Loi ket noi may chu: " + e.getMessage());
        }
    }

    public void chay() {
        try (BufferedReader banPhim = new BufferedReader(new InputStreamReader(System.in))) {
            PrintWriter manHinh = new PrintWriter(System.out, true);
            manHinh.println("Da ket noi toi " + host + ":" + cong + ". Nhap lenh (THOAT de dung):");
            chayVoiLuong(banPhim, manHinh);
        } catch (DonHangException | IOException e) {
            System.err.println("Loi may khach: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int cong = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        new TcpClient(host, cong).chay();
    }
}
