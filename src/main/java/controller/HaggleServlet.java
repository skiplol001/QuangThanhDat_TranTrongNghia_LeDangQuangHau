package controller;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Connection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.PlayerData; // ✅ SỬA: Dùng PlayerData thay vì Player
import model.NguoiChoiDAO; // ✅ THÊM
import util.DBConnection;

@WebServlet("/haggle-item")
public class HaggleServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        System.out.println("=== 💬 HAGGLE SERVLET ĐƯỢC GỌI ===");
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        try {
            HttpSession session = request.getSession();
            
            String itemName = request.getParameter("itemName");
            String discountAmountStr = request.getParameter("discountAmount");
            
            System.out.println("🔍 Haggle Debug:");
            System.out.println("- itemName: " + itemName);
            System.out.println("- discountAmount: " + discountAmountStr);
            
            // ✅ SỬA: Lấy PlayerData từ session (giống GameController)
            PlayerData playerData = (PlayerData) session.getAttribute("player");
            
            // ✅ SỬA: XỬ LÝ KHI PLAYERDATA KHÔNG CÓ TRONG SESSION
            if (playerData == null) {
                System.out.println("⚠️ PlayerData not found in session, trying to get from database...");
                
                Integer playerId = (Integer) session.getAttribute("playerId");
                if (playerId == null) {
                    playerId = 1;
                    session.setAttribute("playerId", playerId);
                    System.out.println("⚠️ Set default playerId: " + playerId);
                }
                
                // Load từ database
                NguoiChoiDAO nguoiChoiDAO = new NguoiChoiDAO();
                playerData = nguoiChoiDAO.loadPlayerData(playerId);
                
                if (playerData != null) {
                    session.setAttribute("player", playerData); // ✅ SET ĐÚNG KEY
                    System.out.println("✅ Loaded PlayerData from database: " + playerData.getIdNguoiChoi());
                } else {
                    System.out.println("❌ Cannot load PlayerData from database");
                    response.getWriter().write("{\"success\": false, \"message\": \"Người chơi không tồn tại\"}");
                    return;
                }
            }
            
            if (itemName == null || discountAmountStr == null) {
                System.out.println("❌ Invalid parameters");
                response.getWriter().write("{\"success\": false, \"message\": \"Thông tin không hợp lệ\"}");
                return;
            }
            
            int discountAmount = Integer.parseInt(discountAmountStr);
            int playerId = playerData.getIdNguoiChoi(); // ✅ Lấy ID từ PlayerData
            
            System.out.println("🎯 Processing haggle for player: " + playerId + ", Money: " + playerData.getTien());
            
            // Thực hiện mặc cả
            HaggleResult result = processHaggle(playerId, itemName, discountAmount, playerData);
            
            if (result.isSuccess()) {
                // Cập nhật session playerData
                playerData.setTien(result.getNewMoney());
                session.setAttribute("player", playerData); // ✅ UPDATE SESSION
                
                String successJson = String.format(
                    "{\"success\": true, \"message\": \"%s\", \"newMoney\": %d, \"discount\": %d}",
                    result.getMessage(), result.getNewMoney(), discountAmount
                );
                System.out.println("✅ Haggle success: " + successJson);
                response.getWriter().write(successJson);
            } else {
                String errorJson = String.format(
                    "{\"success\": false, \"message\": \"%s\"}", result.getMessage()
                );
                System.out.println("❌ Haggle failed: " + errorJson);
                response.getWriter().write(errorJson);
            }
            
        } catch (Exception e) {
            System.err.println("💥 Lỗi trong haggle servlet: " + e.getMessage());
            e.printStackTrace();
            response.getWriter().write("{\"success\": false, \"message\": \"Lỗi server: " + e.getMessage() + "\"}");
        }
        
        System.out.println("=== 💬 HAGGLE SERVLET KẾT THÚC ===");
    }
    
    private HaggleResult processHaggle(int playerId, String itemName, int discountAmount, PlayerData playerData) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // 1. Lấy thông tin vật phẩm
            String sqlItem = "SELECT Gia_Ban FROM Vat_Pham WHERE Ten_SP = ?";
            int originalPrice;
            try (var ps = conn.prepareStatement(sqlItem)) {
                ps.setString(1, itemName);
                var rs = ps.executeQuery();
                if (!rs.next()) {
                    return new HaggleResult(false, "Vật phẩm không tồn tại", playerData.getTien());
                }
                originalPrice = rs.getInt("Gia_Ban");
                System.out.println("💰 Original price: " + originalPrice);
            }
            
            // 2. Kiểm tra discount hợp lệ
            int maxDiscount = (int) (originalPrice * 0.5);
            if (discountAmount <= 0 || discountAmount > maxDiscount) {
                return new HaggleResult(false, 
                    String.format("Số tiền giảm phải từ 1 đến %d$", maxDiscount), 
                    playerData.getTien());
            }
            
            // 3. Tính tỷ lệ thành công
            double successRate = calculateSuccessRate(discountAmount, maxDiscount);
            boolean isSuccessful = Math.random() * 100 <= successRate;
            
            System.out.println("🎲 Success rate: " + successRate + "%, Result: " + isSuccessful);
            
            if (isSuccessful) {
                int newPrice = originalPrice - discountAmount;
                
                // 4. Kiểm tra đủ tiền
                if (playerData.getTien() < newPrice) {
                    return new HaggleResult(false, "Không đủ tiền mua vật phẩm", playerData.getTien());
                }
                
                // 5. Cập nhật tiền trong database
                String sqlUpdateMoney = "UPDATE Nguoi_Choi SET Tien = Tien - ? WHERE ID_Nguoi_Choi = ?";
                try (var ps = conn.prepareStatement(sqlUpdateMoney)) {
                    ps.setInt(1, newPrice);
                    ps.setInt(2, playerId);
                    int rows = ps.executeUpdate();
                    System.out.println("💰 Updated money in DB, rows affected: " + rows);
                }
                
                // 6. Thêm vật phẩm vào kho
                addItemToInventory(conn, playerId, itemName);
                
                conn.commit();
                
                int newMoney = playerData.getTien() - newPrice;
                return new HaggleResult(true, 
                    String.format("Mặc cả thành công! Bạn đã mua %s với giá %d$ (tiết kiệm %d$)", 
                                 itemName, newPrice, discountAmount),
                    newMoney);
                
            } else {
                conn.commit();
                return new HaggleResult(false, 
                    "Mặc cả thất bại! Khách hàng không đồng ý với mức giá này", 
                    playerData.getTien());
            }
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }
    private double calculateSuccessRate(int discountAmount, int maxDiscount) {
        // Logic tính tỷ lệ thành công: 
        // - Giảm ít: tỷ lệ cao (80-100%)
        // - Giảm nhiều: tỷ lệ thấp (10-30%)
        double ratio = (double) discountAmount / maxDiscount;
        return 80 - (ratio * 70); // Từ 80% giảm xuống còn 10%
    }
    
    private void addItemToInventory(java.sql.Connection conn, int playerId, String itemName) throws SQLException {
        // Kiểm tra xem đã có vật phẩm chưa
        String sqlCheck = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
        try (var ps = conn.prepareStatement(sqlCheck)) {
            ps.setInt(1, playerId);
            ps.setString(2, itemName);
            var rs = ps.executeQuery();
            
            if (rs.next()) {
                // Update số lượng
                String sqlUpdate = "UPDATE Kho_Do SET So_Luong = So_Luong + 1 WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                try (var psUpdate = conn.prepareStatement(sqlUpdate)) {
                    psUpdate.setInt(1, playerId);
                    psUpdate.setString(2, itemName);
                    psUpdate.executeUpdate();
                }
            } else {
                // Thêm mới
                String sqlInsert = "INSERT INTO Kho_Do (ID_Nguoi_Choi, Ten_SP, So_Luong) VALUES (?, ?, 1)";
                try (var psInsert = conn.prepareStatement(sqlInsert)) {
                    psInsert.setInt(1, playerId);
                    psInsert.setString(2, itemName);
                    psInsert.executeUpdate();
                }
            }
        }
    }
    
    // Inner class để trả kết quả mặc cả
    private static class HaggleResult {
        private boolean success;
        private String message;
        private int newMoney;
        
        public HaggleResult(boolean success, String message, int newMoney) {
            this.success = success;
            this.message = message;
            this.newMoney = newMoney;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getNewMoney() { return newMoney; }
    }
}