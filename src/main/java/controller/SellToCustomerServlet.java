package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.KhachHang;
import model.PlayerData;
import util.DBConnection;

@WebServlet("/sell-to-customer")
public class SellToCustomerServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        
        Connection conn = null;
        try {
            // Lấy customerId từ request parameter
            String customerId = request.getParameter("customerId");
            KhachHang currentCustomer = (KhachHang) session.getAttribute("currentCustomer");
            PlayerData playerData = (PlayerData) session.getAttribute("playerData");
            
            // DEBUG: Log thông tin
            System.out.println("🔍 DEBUG SellToCustomer:");
            System.out.println("  - customerId from param: " + customerId);
            System.out.println("  - currentCustomer from session: " + (currentCustomer != null ? currentCustomer.getMaKH() : "null"));
            System.out.println("  - playerData from session: " + (playerData != null ? "exists" : "null"));
            
            // Kiểm tra session playerData
            if (playerData == null) {
                System.out.println("❌ Lỗi: playerData is null in session");
                // Thử lấy lại từ database
                playerData = loadPlayerDataFromDatabase(session);
                if (playerData == null) {
                    response.getWriter().write("{\"success\": false, \"message\": \"Không tìm thấy dữ liệu người chơi. Vui lòng đăng nhập lại.\"}");
                    return;
                }
                session.setAttribute("playerData", playerData);
            }
            
            // Kiểm tra khách hàng
            if (currentCustomer == null && customerId != null) {
                // Thử load khách hàng từ database nếu có customerId
                currentCustomer = loadCustomerFromDatabase(customerId);
                if (currentCustomer != null) {
                    session.setAttribute("currentCustomer", currentCustomer);
                }
            }
            
            if (currentCustomer == null) {
                response.getWriter().write("{\"success\": false, \"message\": \"Không có khách hàng để bán\"}");
                return;
            }
            
            conn = DBConnection.getConnection();
            
            // Kiểm tra xem người chơi có đủ vật phẩm không
            String checkResult = checkInventoryForCustomer(conn, playerData.getIdNguoiChoi(), currentCustomer.getVatPhamYeuCau());
            
            if (!checkResult.equals("OK")) {
                response.getWriter().write("{\"success\": false, \"message\": \"Vật phẩm không đủ: \" + checkResult}");
                return;
            }
            
            // Thực hiện bán hàng
            boolean sellSuccess = processSale(conn, playerData, currentCustomer);
            
            if (sellSuccess) {
                String customerName = currentCustomer.getTen();
                
                // Cập nhật session
                session.setAttribute("playerData", playerData);
                session.removeAttribute("currentCustomer");
                
                response.getWriter().write("{\"success\": true, \"message\": \"Bán hàng thành công cho " + customerName + "! +50 bonus!\"}");
                System.out.println("✅ Đã bán hàng cho: " + customerName);
                
            } else {
                response.getWriter().write("{\"success\": false, \"message\": \"Bán hàng thất bại\"}");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"success\": false, \"message\": \"Lỗi server: \" + e.getMessage()}");
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
    }
    
    /**
     * Load player data từ database nếu session bị mất
     */
    private PlayerData loadPlayerDataFromDatabase(HttpSession session) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            // Giả sử player ID được lưu trong session với key "playerId"
            Integer playerId = (Integer) session.getAttribute("playerId");
            if (playerId == null) {
                // Nếu không có playerId, thử dùng mặc định
                playerId = 1;
            }
            
            String sql = "SELECT ID_Nguoi_Choi, Ten_Nguoi_Choi, Tien, Diem_Tinh_Than, So_Ngay_Choi FROM Nguoi_Choi WHERE ID_Nguoi_Choi = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, playerId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    PlayerData playerData = new PlayerData();
                    playerData.setIdNguoiChoi(rs.getInt("ID_Nguoi_Choi"));
                    playerData.setTenNguoiChoi(rs.getString("Ten_Nguoi_Choi"));
                    playerData.setTien(rs.getInt("Tien"));
                    playerData.setDiemTinhThan(rs.getInt("Diem_Tinh_Than"));
                    playerData.setSoNgayChoi(rs.getInt("So_Ngay_Choi"));
                    return playerData;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
        return null;
    }
    
    /**
     * Load khách hàng từ database
     */
    private KhachHang loadCustomerFromDatabase(String customerId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            // Thử tìm trong Khach_Hang_Tam_Thoi trước
            String sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong FROM Khach_Hang_Tam_Thoi WHERE Ma_KH = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, customerId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    KhachHang customer = new KhachHang();
                    customer.setMaKH(rs.getString("Ma_KH"));
                    customer.setTen(rs.getString("Ten_Khach_Hang"));
                    customer.setTuoi(rs.getInt("Tuoi"));
                    customer.setGioiTinh(rs.getString("Gioi_Tinh"));
                    customer.setMaVong(rs.getString("Ma_Vong"));
                    customer.setLaVong(rs.getBoolean("La_Vong"));
                    
                    // Load vật phẩm yêu cầu
                    loadRequiredItems(conn, customer);
                    return customer;
                }
            }
            
            // Nếu không tìm thấy, thử tìm trong Khach_Hang_Goc
            sql = "SELECT Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh FROM Khach_Hang_Goc WHERE Ma_KH = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, customerId);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    KhachHang customer = new KhachHang();
                    customer.setMaKH(rs.getString("Ma_KH"));
                    customer.setTen(rs.getString("Ten_Khach_Hang"));
                    customer.setTuoi(rs.getInt("Tuoi"));
                    customer.setGioiTinh(rs.getString("Gioi_Tinh"));
                    customer.setLaVong(false);
                    
                    // Load vật phẩm yêu cầu
                    loadRequiredItems(conn, customer);
                    return customer;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
        return null;
    }
    
    /**
     * Load vật phẩm yêu cầu của khách hàng
     */
    private void loadRequiredItems(Connection conn, KhachHang customer) throws SQLException {
        // Đây là phần logic để load vật phẩm yêu cầu từ database
        // Tạm thời set một số vật phẩm mặc định dựa trên loại khách hàng
        
        java.util.Map<String, Integer> requiredItems = new java.util.HashMap<>();
        
        if (customer.isLaVong()) {
            // Vong thường yêu cầu thuốc
            requiredItems.put("Thuốc", 1);
        } else {
            // Khách hàng bình thường
            if (customer.getTuoi() < 20) {
                requiredItems.put("Bánh mì", 1);
                requiredItems.put("Nước suối", 1);
            } else {
                requiredItems.put("Cà phê", 1);
                requiredItems.put("Bánh ngọt", 1);
            }
        }
        
        customer.setVatPhamYeuCau(requiredItems);
    }
    
    private String checkInventoryForCustomer(Connection conn, int playerId, java.util.Map<String, Integer> requiredItems) throws SQLException {
        if (requiredItems == null || requiredItems.isEmpty()) {
            return "Khách hàng không có yêu cầu vật phẩm";
        }
        
        StringBuilder missingItems = new StringBuilder();
        
        for (java.util.Map.Entry<String, Integer> entry : requiredItems.entrySet()) {
            String itemName = entry.getKey();
            int requiredQuantity = entry.getValue();
            
            String sql = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, playerId);
                pstmt.setString(2, itemName);
                ResultSet rs = pstmt.executeQuery();
                
                int currentQuantity = 0;
                if (rs.next()) {
                    currentQuantity = rs.getInt("So_Luong");
                }
                
                if (currentQuantity < requiredQuantity) {
                    int missing = requiredQuantity - currentQuantity;
                    missingItems.append("Thiếu ").append(missing).append(" ").append(itemName).append(", ");
                }
            }
        }
        
        if (missingItems.length() > 0) {
            return missingItems.substring(0, missingItems.length() - 2);
        }
        
        return "OK";
    }
    
    private boolean processSale(Connection conn, PlayerData playerData, KhachHang customer) throws SQLException {
        java.util.Map<String, Integer> requiredItems = customer.getVatPhamYeuCau();
        int totalMoney = 50; // Base bonus +50
        
        conn.setAutoCommit(false); // Bắt đầu transaction
        
        try {
            // 1. Trừ vật phẩm trong kho
            for (java.util.Map.Entry<String, Integer> entry : requiredItems.entrySet()) {
                String itemName = entry.getKey();
                int requiredQuantity = entry.getValue();
                
                // Lấy số lượng hiện tại
                String selectSql = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                int currentQuantity = 0;
                try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                    selectStmt.setInt(1, playerData.getIdNguoiChoi());
                    selectStmt.setString(2, itemName);
                    ResultSet rs = selectStmt.executeQuery();
                    if (rs.next()) {
                        currentQuantity = rs.getInt("So_Luong");
                    }
                }
                
                // Kiểm tra lại số lượng
                if (currentQuantity < requiredQuantity) {
                    throw new SQLException("Không đủ " + itemName + " trong kho");
                }
                
                // Cập nhật hoặc xóa vật phẩm
                if (currentQuantity == requiredQuantity) {
                    String deleteSql = "DELETE FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                    try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                        deleteStmt.setInt(1, playerData.getIdNguoiChoi());
                        deleteStmt.setString(2, itemName);
                        deleteStmt.executeUpdate();
                    }
                } else {
                    String updateSql = "UPDATE Kho_Do SET So_Luong = ? WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setInt(1, currentQuantity - requiredQuantity);
                        updateStmt.setInt(2, playerData.getIdNguoiChoi());
                        updateStmt.setString(3, itemName);
                        updateStmt.executeUpdate();
                    }
                }
                
                // Tính tiền từ vật phẩm
                int itemPrice = getItemPrice(conn, itemName);
                totalMoney += itemPrice * requiredQuantity;
                
                System.out.println("💰 Vật phẩm: " + itemName + " x" + requiredQuantity + " = " + (itemPrice * requiredQuantity));
            }
            
            // 2. Cộng tiền cho người chơi
            int newMoney = playerData.getTien() + totalMoney;
            playerData.setTien(newMoney);
            
            // 3. Cập nhật điểm tinh thần
            if (customer.isLaVong()) {
                playerData.setDiemTinhThan(Math.max(0, playerData.getDiemTinhThan() - 10));
            } else {
                playerData.setDiemTinhThan(Math.min(100, playerData.getDiemTinhThan() + 5));
            }
            
            // 4. Cập nhật số khách phục vụ trong ngày
            updateCustomerServedCount(conn, playerData.getIdNguoiChoi());
            
            // 5. Cập nhật database
            updatePlayerData(conn, playerData);
            
            // Commit transaction
            conn.commit();
            
            System.out.println("💰 Tổng thu nhập từ bán hàng: " + totalMoney + " (trong đó +50 bonus)");
            System.out.println("💰 Tiền mới của người chơi: " + newMoney);
            return true;
            
        } catch (SQLException e) {
            // Rollback nếu có lỗi
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
    
    /**
     * Cập nhật số khách phục vụ trong ngày
     */
    private void updateCustomerServedCount(Connection conn, int playerId) throws SQLException {
        // Lấy ngày hiện tại
        java.sql.Date currentDate = new java.sql.Date(System.currentTimeMillis());
        
        // Kiểm tra xem đã có bản ghi cho ngày hôm nay chưa
        String checkSql = "SELECT ID_LichSu, So_Khach_Hang_Phuc_Vu FROM Lich_Su_Ngay_Choi WHERE ID_Nguoi_Choi = ? AND Ngay_Choi = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, playerId);
            checkStmt.setDate(2, currentDate);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                // Đã có bản ghi, cập nhật số lượng
                int currentCount = rs.getInt("So_Khach_Hang_Phuc_Vu");
                int idLichSu = rs.getInt("ID_LichSu");
                
                String updateSql = "UPDATE Lich_Su_Ngay_Choi SET So_Khach_Hang_Phuc_Vu = ? WHERE ID_LichSu = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, currentCount + 1);
                    updateStmt.setInt(2, idLichSu);
                    updateStmt.executeUpdate();
                }
            } else {
                // Chưa có bản ghi, tạo mới
                String insertSql = "INSERT INTO Lich_Su_Ngay_Choi (ID_Nguoi_Choi, Ngay_Choi, So_Khach_Hang_Phuc_Vu) VALUES (?, ?, 1)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, playerId);
                    insertStmt.setDate(2, currentDate);
                    insertStmt.executeUpdate();
                }
            }
        }
    }
    
    private int getItemPrice(Connection conn, String itemName) throws SQLException {
        String sql = "SELECT Gia_Ban FROM Vat_Pham WHERE Ten_SP = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, itemName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("Gia_Ban");
            }
        }
        return 50; // Default price
    }
    
    private void updatePlayerData(Connection conn, PlayerData playerData) throws SQLException {
        String sql = "UPDATE Nguoi_Choi SET Tien = ?, Diem_Tinh_Than = ? WHERE ID_Nguoi_Choi = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, playerData.getTien());
            pstmt.setInt(2, playerData.getDiemTinhThan());
            pstmt.setInt(3, playerData.getIdNguoiChoi());
            pstmt.executeUpdate();
        }
    }
}