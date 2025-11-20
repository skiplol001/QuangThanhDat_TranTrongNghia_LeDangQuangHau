package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import util.DBConnection;

public class KhachHangDAO {
    
    public List<KhachHang> getAllKhachHangGoc() throws SQLException {
        List<KhachHang> customers = new ArrayList<>();
        String sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh FROM Khach_Hang_Goc";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                KhachHang customer = new KhachHang();
                customer.setMaKH(rs.getString("Ma_KH"));
                customer.setTen(rs.getString("Ten_Khach_Hang"));
                customer.setTuoi(rs.getInt("Tuoi"));
                customer.setGioiTinh(rs.getString("Gioi_Tinh"));
                customers.add(customer);
            }
        }
        return customers;
    }
    
    public KhachHang getRandomCustomer() throws SQLException {
        // ✅ FIX: Lấy ngẫu nhiên từ Khach_Hang_Tam_Thoi
        String sql = "SELECT TOP 1 Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong " +
                    "FROM Khach_Hang_Tam_Thoi " +
                    "ORDER BY NEWID()";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                KhachHang customer = new KhachHang();
                customer.setMaKH(rs.getString("Ma_KH"));
                customer.setTen(rs.getString("Ten_Khach_Hang"));
                customer.setTuoi(rs.getInt("Tuoi"));
                customer.setGioiTinh(rs.getString("Gioi_Tinh"));
                customer.setLaVong(rs.getBoolean("La_Vong"));
                customer.setMaVong(rs.getString("Ma_Vong"));
                
                // Tạo avatar path
                if (customer.isLaVong()) {
                    customer.setAvatarPath("/images/ghost.png");
                } else {
                    Random random = new Random();
                    int avatarNumber = random.nextInt(5) + 1;
                    String genderCode = customer.getGioiTinh().equals("Nam") ? "1" : "0";
                    customer.setAvatarPath("/imges/KH/" + avatarNumber + "_" + genderCode + ".png");
                }
                
                return customer;
            }
        }
        return null;
    }
    
    public List<KhachHang> getDailyCustomers(int count) throws SQLException {
        // ✅ FIX: Lấy từ Khach_Hang_Tam_Thoi
        String sql = "SELECT TOP (?) Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong " +
                    "FROM Khach_Hang_Tam_Thoi";
        
        List<KhachHang> customers = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, count);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                KhachHang customer = new KhachHang();
                customer.setMaKH(rs.getString("Ma_KH"));
                customer.setTen(rs.getString("Ten_Khach_Hang"));
                customer.setTuoi(rs.getInt("Tuoi"));
                customer.setGioiTinh(rs.getString("Gioi_Tinh"));
                customer.setLaVong(rs.getBoolean("La_Vong"));
                customer.setMaVong(rs.getString("Ma_Vong"));
                
                // Tạo avatar path
                if (customer.isLaVong()) {
                    customer.setAvatarPath("/images/ghost.png");
                } else {
                    Random random = new Random();
                    int avatarNumber = random.nextInt(5) + 1;
                    String genderCode = customer.getGioiTinh().equals("Nam") ? "1" : "0";
                    customer.setAvatarPath("/imges/KH/" + avatarNumber + "_" + genderCode + ".png");
                }
                
                customers.add(customer);
            }
        }
        return customers;
    }
    
    // THÊM METHOD: Lấy tất cả khách hàng tạm thời
    public List<KhachHang> getAllKhachHangTamThoi() throws SQLException {
        List<KhachHang> customers = new ArrayList<>();
        String sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong FROM Khach_Hang_Tam_Thoi";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                KhachHang customer = new KhachHang(
                    rs.getString("Ten_Khach_Hang"),
                    rs.getInt("Tuoi"),
                    rs.getString("Gioi_Tinh"),
                    rs.getString("Ma_KH"),
                    rs.getBoolean("La_Vong")
                );
                customer.setMaVong(rs.getString("Ma_Vong"));
                customers.add(customer);
            }
        }
        return customers;
    }
}