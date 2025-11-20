package model;

import java.sql.*;
import java.util.*;
import util.DBConnection;

public class QuanLyKhachHang {

    public QuanLyKhachHang() {
        initDatabase();
    }

    private void initDatabase() {
        try (Connection conn = DBConnection.getConnection()) {
            Statement stmt = conn.createStatement();

            // ✅ FIX: Tạo bảng theo ĐÚNG cấu trúc database thực tế
            String createKhachHangGocTable
                    = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Khach_Hang_Goc' AND xtype='U') "
                    + "CREATE TABLE Khach_Hang_Goc ("
                    + "   Ma_KH VARCHAR(10) PRIMARY KEY,"
                    + "   Ten_Khach_Hang NVARCHAR(100),"
                    + "   Tuoi INT,"
                    + "   Gioi_Tinh NVARCHAR(10)"
                    + ")";

            String createKhachHangTamThoiTable
                    = "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Khach_Hang_Tam_Thoi' AND xtype='U') "
                    + "CREATE TABLE Khach_Hang_Tam_Thoi ("
                    + "   Ma_KH VARCHAR(10) PRIMARY KEY,"
                    + "   Ten_Khach_Hang NVARCHAR(100),"
                    + "   Tuoi INT,"
                    + "   Gioi_Tinh NVARCHAR(10),"
                    + "   Ma_Vong VARCHAR(10),"
                    + "   La_Vong BIT"
                    + ")";

            stmt.execute(createKhachHangGocTable);
            stmt.execute(createKhachHangTamThoiTable);

            // Kiểm tra và insert dữ liệu mẫu nếu bảng trống
            if (isTableEmpty("Khach_Hang_Goc")) {
                insertDefaultKhachHangGoc();
            }
            if (isTableEmpty("Khach_Hang_Tam_Thoi")) {
                insertDefaultKhachHangTamThoi();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khởi tạo database Khách Hàng: " + e.getMessage(), e);
        }
    }

    private boolean isTableEmpty(String tableName) {
        try (Connection conn = DBConnection.getConnection(); 
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {

            return rs.next() && rs.getInt(1) == 0;
        } catch (SQLException e) {
            return true;
        }
    }

    private void insertDefaultKhachHangGoc() {
        // ✅ Dùng dữ liệu từ database thực tế của bạn
        String sql = "INSERT INTO Khach_Hang_Goc (Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Dữ liệu từ file danh_khach_hang_that.txt
            Object[][] customers = {
                {"KH003", "Tiểu Lạc", 18, "Nữ"},
                {"KH004", "Shyn Mụi Mụi", 20, "Nữ"},
                {"KH10", "Huyền Thanh Tố Uyển", 19, "Nữ"},
                {"KH012", "Lữ Khách Phương Bắc", 18, "Nam"},
                {"KH013", "Vua Ăn Đòn", 18, "Nam"},
                {"KH014", "Sứ Giả Khe Nứt", 21, "Nữ"},
                {"KH015", "Khách Tây", 26, "Nữ"},
                {"KH016", "Lữ Khách Phương Bắc", 27, "Nam"},
                {"KH017", "Du Khách Phương Nam", 27, "Nữ"},
                {"KH018", "Khách Tây", 18, "Nam"}
            };

            for (Object[] customer : customers) {
                pstmt.setString(1, (String) customer[0]);
                pstmt.setString(2, (String) customer[1]);
                pstmt.setInt(3, (Integer) customer[2]);
                pstmt.setString(4, (String) customer[3]);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            System.out.println("✅ Đã thêm " + customers.length + " khách hàng gốc");
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm khách hàng gốc: " + e.getMessage());
        }
    }

    private void insertDefaultKhachHangTamThoi() {
        // ✅ Dùng dữ liệu từ file danh_sach_khach_hang.txt
        String sql = "INSERT INTO Khach_Hang_Tam_Thoi (Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Dữ liệu từ file danh_sach_khach_hang.txt
            Object[][] tempCustomers = {
                {"V4844", "Liễu Như Yên", 129, "Nữ", "V4844", true},
                {"KH003", "Tiểu Lạc", 18, "Nữ", null, false},
                {"V3409", "Shyn Mụi Mụi", 173, "Nữ", "V3409", true},
                {"KH005", "Tăng Quốc Cường", 28, "Nam", null, false},
                {"V3085", "Thầy Bạch", 150, "Nam", "V3085", true},
                {"V5504", "Nguyệt Lam Tiểu Thư", 189, "Nữ", "V5504", true},
                {"KH10", "Huyền Thanh Tố Uyển", 19, "Nữ", null, false},
                {"V9039", "Lữ Khách Phương Bắc", 128, "Nữ", "V9039", true},
                {"KH012", "Lữ Khách Phương Bắc", 18, "Nam", null, false},
                {"KH013", "Vua Ăn Đòn", 18, "Nam", null, false}
            };

            for (Object[] customer : tempCustomers) {
                pstmt.setString(1, (String) customer[0]);
                pstmt.setString(2, (String) customer[1]);
                pstmt.setInt(3, (Integer) customer[2]);
                pstmt.setString(4, (String) customer[3]);
                pstmt.setString(5, (String) customer[4]);
                pstmt.setBoolean(6, (Boolean) customer[5]);
                pstmt.addBatch();
            }
            pstmt.executeBatch();
            System.out.println("✅ Đã thêm " + tempCustomers.length + " khách hàng tạm thời");
        } catch (SQLException e) {
            System.err.println("❌ Lỗi thêm khách hàng tạm thời: " + e.getMessage());
        }
    }

    public List<KhachHang> layDanhSachKhachHangHomNay() {
        List<KhachHang> result = new ArrayList<>();
        
        // ✅ Lấy từ bảng Khach_Hang_Tam_Thoi (không cần tạo mới)
        String sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong FROM Khach_Hang_Tam_Thoi";

        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql); 
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                KhachHang khachHang = new KhachHang(
                    rs.getString("Ten_Khach_Hang"),
                    rs.getInt("Tuoi"),
                    rs.getString("Gioi_Tinh"),
                    rs.getString("Ma_KH"),
                    rs.getBoolean("La_Vong")
                );
                khachHang.setMaVong(rs.getString("Ma_Vong"));
                
                // Tạo avatar path
                if (khachHang.isLaVong()) {
                    khachHang.setAvatarPath("/images/ghost.png");
                } else {
                    // Avatar ngẫu nhiên cho khách thường
                    Random random = new Random();
                    int avatarNumber = random.nextInt(5) + 1;
                    String genderCode = khachHang.getGioiTinh().equals("Nam") ? "1" : "0";
                    khachHang.setAvatarPath("/imges/KH/" + avatarNumber + "_" + genderCode + ".png");
                }
                
                result.add(khachHang);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách khách hàng: " + e.getMessage(), e);
        }

        return result;
    }

    public List<KhachHang> taiDanhSachKhachHang() {
        return layDanhSachKhachHangHomNay();
    }

    public List<KhachHang> getDanhSachKhachHangGoc() {
        List<KhachHang> result = new ArrayList<>();
        String sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh FROM Khach_Hang_Goc";

        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql); 
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                KhachHang khachHang = new KhachHang(
                    rs.getString("Ten_Khach_Hang"),
                    rs.getInt("Tuoi"),
                    rs.getString("Gioi_Tinh"),
                    rs.getString("Ma_KH"),
                    false
                );
                result.add(khachHang);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách khách hàng gốc: " + e.getMessage(), e);
        }

        return result;
    }

    public KhachHang getKhachHangNgauNhien() {
        List<KhachHang> danhSach = taiDanhSachKhachHang();
        if (danhSach.isEmpty()) {
            return null;
        }
        Random random = new Random();
        return danhSach.get(random.nextInt(danhSach.size()));
    }

    public int demSoKhachVong(List<KhachHang> danhSach) {
        int count = 0;
        for (KhachHang kh : danhSach) {
            if (kh.isLaVong()) {
                count++;
            }
        }
        return count;
    }

    public int demSoKhachThuong(List<KhachHang> danhSach) {
        int count = 0;
        for (KhachHang kh : danhSach) {
            if (!kh.isLaVong()) {
                count++;
            }
        }
        return count;
    }
    
    // ✅ THÊM METHOD: Lấy khách hàng theo mã
    public KhachHang getKhachHangByMaKH(String maKH) {
        String sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong FROM Khach_Hang_Tam_Thoi WHERE Ma_KH = ?";
        
        try (Connection conn = DBConnection.getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maKH);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                KhachHang khachHang = new KhachHang(
                    rs.getString("Ten_Khach_Hang"),
                    rs.getInt("Tuoi"),
                    rs.getString("Gioi_Tinh"),
                    rs.getString("Ma_KH"),
                    rs.getBoolean("La_Vong")
                );
                khachHang.setMaVong(rs.getString("Ma_Vong"));
                return khachHang;
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy khách hàng theo mã: " + e.getMessage());
        }
        return null;
    }
}