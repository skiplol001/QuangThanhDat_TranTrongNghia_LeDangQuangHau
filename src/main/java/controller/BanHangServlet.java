package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.PlayerData;
import model.NguoiChoiDAO;
import util.DBConnection;

@WebServlet("/sell-item")
public class BanHangServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        System.out.println("=== 💰 SELL ITEM SERVLET ĐƯỢC GỌI ===");
        
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            HttpSession session = request.getSession();
            
            // Lấy PlayerData từ session
            PlayerData playerData = (PlayerData) session.getAttribute("player");
            
            // Xử lý khi PlayerData không có
            if (playerData == null) {
                System.out.println("⚠️ PlayerData not found in session, trying to get from database...");
                
                Integer playerId = (Integer) session.getAttribute("playerId");
                if (playerId == null) {
                    playerId = 1;
                    session.setAttribute("playerId", playerId);
                }
                
                NguoiChoiDAO nguoiChoiDAO = new NguoiChoiDAO();
                playerData = nguoiChoiDAO.loadPlayerData(playerId);
                
                if (playerData != null) {
                    session.setAttribute("player", playerData);
                } else {
                    String errorJson = "{\"success\":false,\"message\":\"Người chơi không tồn tại\"}";
                    out.print(errorJson);
                    return;
                }
            }
            
            String itemName = request.getParameter("itemName");
            String quantityStr = request.getParameter("quantity");
            
            System.out.println("🔍 Sell Item Debug:");
            System.out.println("- Player ID: " + playerData.getIdNguoiChoi());
            System.out.println("- Player Money: " + playerData.getTien());
            System.out.println("- Item Name: " + itemName);
            System.out.println("- Quantity: " + quantityStr);
            
            if (itemName == null || itemName.trim().isEmpty()) {
                System.out.println("❌ Item name is null or empty");
                String errorJson = "{\"success\":false,\"message\":\"Tên vật phẩm không hợp lệ\"}";
                out.print(errorJson);
                return;
            }
            
            int quantity = 1; // Mặc định bán 1 cái
            if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                try {
                    quantity = Integer.parseInt(quantityStr);
                    if (quantity <= 0) {
                        String errorJson = "{\"success\":false,\"message\":\"Số lượng phải lớn hơn 0\"}";
                        out.print(errorJson);
                        return;
                    }
                } catch (NumberFormatException e) {
                    String errorJson = "{\"success\":false,\"message\":\"Số lượng không hợp lệ\"}";
                    out.print(errorJson);
                    return;
                }
            }
            
            // Thực hiện bán vật phẩm
            SellResult result = sellItem(playerData.getIdNguoiChoi(), itemName, quantity, playerData);
            
            if (result.isSuccess()) {
                // Cập nhật PlayerData trong session
                playerData.setTien(result.getNewMoney());
                playerData.setInventory(result.getNewInventory());
                session.setAttribute("player", playerData);
                
                String successJson = String.format(
                    "{\"success\":true,\"newMoney\":%d,\"itemName\":\"%s\",\"quantity\":%d,\"message\":\"%s\"}",
                    result.getNewMoney(), itemName, quantity, result.getMessage()
                );
                System.out.println("📤 Sending JSON: " + successJson);
                out.print(successJson);
                
            } else {
                String errorJson = String.format(
                    "{\"success\":false,\"message\":\"%s\"}", result.getMessage()
                );
                System.out.println("📤 Sending JSON: " + errorJson);
                out.print(errorJson);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi trong sell servlet: " + e.getMessage());
            e.printStackTrace();
            String errorJson = "{\"success\":false,\"message\":\"Lỗi server: " + e.getMessage() + "\"}";
            out.print(errorJson);
        }
        
        System.out.println("=== 💰 SERVLET KẾT THÚC ===");
    }
    
    private SellResult sellItem(int playerId, String itemName, int quantity, PlayerData playerData) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            // 1. Kiểm tra vật phẩm có tồn tại và lấy giá bán
            String sqlItem = "SELECT Gia_Ban FROM Vat_Pham WHERE Ten_SP = ?";
            int sellPrice;
            try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                ps.setString(1, itemName);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    return new SellResult(false, "Vật phẩm không tồn tại", playerData.getTien(), playerData.getInventory());
                }
                sellPrice = rs.getInt("Gia_Ban");
            }
            
            // 2. Kiểm tra số lượng vật phẩm trong kho
            String sqlCheckInventory = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
            int currentQuantity;
            try (PreparedStatement ps = conn.prepareStatement(sqlCheckInventory)) {
                ps.setInt(1, playerId);
                ps.setString(2, itemName);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    return new SellResult(false, "Bạn không có vật phẩm này trong kho", playerData.getTien(), playerData.getInventory());
                }
                currentQuantity = rs.getInt("So_Luong");
            }
            
            // 3. Kiểm tra đủ số lượng để bán
            if (currentQuantity < quantity) {
                return new SellResult(false, 
                    String.format("Chỉ có %d %s trong kho", currentQuantity, itemName), 
                    playerData.getTien(), playerData.getInventory());
            }
            
            // 4. Tính tổng tiền bán được (80% giá gốc)
            int totalEarned = (int) (sellPrice * quantity * 0.8);
            
            // 5. Cộng tiền cho người chơi
            String sqlUpdateMoney = "UPDATE Nguoi_Choi SET Tien = Tien + ? WHERE ID_Nguoi_Choi = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateMoney)) {
                ps.setInt(1, totalEarned);
                ps.setInt(2, playerId);
                ps.executeUpdate();
            }
            
            // 6. Trừ vật phẩm khỏi kho
            if (currentQuantity == quantity) {
                // Xóa nếu bán hết
                String sqlDeleteItem = "DELETE FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlDeleteItem)) {
                    ps.setInt(1, playerId);
                    ps.setString(2, itemName);
                    ps.executeUpdate();
                }
            } else {
                // Cập nhật số lượng
                String sqlUpdateQuantity = "UPDATE Kho_Do SET So_Luong = So_Luong - ? WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateQuantity)) {
                    ps.setInt(1, quantity);
                    ps.setInt(2, playerId);
                    ps.setString(3, itemName);
                    ps.executeUpdate();
                }
            }
            
            conn.commit();
            
            // 7. Cập nhật inventory mới
            Map<String, Integer> newInventory = getUpdatedInventory(playerId);
            int newMoney = playerData.getTien() + totalEarned;
            
            return new SellResult(true, 
                String.format("Bán thành công %d %s! Thu về %d$", quantity, itemName, totalEarned),
                newMoney, newInventory);
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }
    
    private Map<String, Integer> getUpdatedInventory(int playerId) throws SQLException {
        Map<String, Integer> inventory = new HashMap<>();
        String sql = "SELECT Ten_SP, So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                inventory.put(rs.getString("Ten_SP"), rs.getInt("So_Luong"));
            }
        }
        return inventory;
    }
    
    // Inner class để trả kết quả bán hàng
    private static class SellResult {
        private boolean success;
        private String message;
        private int newMoney;
        private Map<String, Integer> newInventory;
        
        public SellResult(boolean success, String message, int newMoney, Map<String, Integer> newInventory) {
            this.success = success;
            this.message = message;
            this.newMoney = newMoney;
            this.newInventory = newInventory;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getNewMoney() { return newMoney; }
        public Map<String, Integer> getNewInventory() { return newInventory; }
    }
}