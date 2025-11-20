package controller;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.DBConnection;

@WebServlet("/get-level-summary")
public class LevelSummaryServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        
        try {
            // Lấy playerData từ session
            Object playerDataObj = session.getAttribute("playerData");
            int playerId = 1; // Mặc định
            
            if (playerDataObj != null) {
                // Nếu có playerData trong session, lấy ID
                try {
                    Class<?> playerDataClass = playerDataObj.getClass();
                    java.lang.reflect.Method getIdMethod = playerDataClass.getMethod("getIdNguoiChoi");
                    playerId = (Integer) getIdMethod.invoke(playerDataObj);
                } catch (Exception e) {
                    System.out.println("❌ Không thể lấy playerId từ session, sử dụng mặc định: " + e.getMessage());
                }
            }
            
            // Lấy thống kê từ database
            LevelStats stats = getLevelStatsFromDatabase(playerId);
            
            // Tạo response JSON
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            
            String jsonResponse = String.format(
                "{\"success\": true, \"levelStats\": {" +
                "\"currentSpirit\": %d, " +
                "\"totalRevenue\": %d, " +
                "\"totalCustomersServed\": %d, " +
                "\"realCustomersServed\": %d, " +
                "\"ghostCustomersServed\": %d, " +
                "\"currentMoney\": %d, " +
                "\"achievements\": [\"Hoàn thành màn chơi!\", \"Phục vụ %d khách\", \"Thu về %d$\"]" +
                "}}",
                stats.currentSpirit, stats.totalRevenue, stats.totalCustomersServed,
                stats.realCustomersServed, stats.ghostCustomersServed, stats.currentMoney,
                stats.totalCustomersServed, stats.totalRevenue
            );
            
            System.out.println("📊 Gửi dữ liệu tổng kết: " + jsonResponse);
            response.getWriter().write(jsonResponse);
            
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback: gửi dữ liệu mặc định
            sendFallbackResponse(response);
        }
    }
    
    private LevelStats getLevelStatsFromDatabase(int playerId) {
        LevelStats stats = new LevelStats();
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            
            // 1. Lấy thông tin người chơi hiện tại
            String playerSql = "SELECT Tien, Diem_Tinh_Than FROM Nguoi_Choi WHERE ID_Nguoi_Choi = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(playerSql)) {
                pstmt.setInt(1, playerId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    stats.currentMoney = rs.getInt("Tien");
                    stats.currentSpirit = rs.getInt("Diem_Tinh_Than");
                }
            }
            
            // 2. Lấy tổng số khách phục vụ trong ngày hôm nay
            java.sql.Date currentDate = new java.sql.Date(System.currentTimeMillis());
            String customerSql = "SELECT So_Khach_Hang_Phuc_Vu FROM Lich_Su_Ngay_Choi WHERE ID_Nguoi_Choi = ? AND Ngay_Choi = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(customerSql)) {
                pstmt.setInt(1, playerId);
                pstmt.setDate(2, currentDate);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    stats.totalCustomersServed = rs.getInt("So_Khach_Hang_Phuc_Vu");
                }
            }
            
            // 3. Tính tổng doanh thu (tạm thời dùng công thức đơn giản)
            stats.totalRevenue = stats.currentMoney; // Giả sử doanh thu = tiền hiện tại
            
            // 4. Phân loại khách hàng (tạm thời ước tính)
            stats.realCustomersServed = (int) (stats.totalCustomersServed * 0.8); // 80% khách thật
            stats.ghostCustomersServed = stats.totalCustomersServed - stats.realCustomersServed; // 20% khách vong
            
            System.out.println("📊 Thống kê từ database:");
            System.out.println("  - Tiền hiện tại: " + stats.currentMoney);
            System.out.println("  - Điểm tinh thần: " + stats.currentSpirit);
            System.out.println("  - Tổng khách phục vụ: " + stats.totalCustomersServed);
            
        } catch (SQLException e) {
            e.printStackTrace();
            // Nếu có lỗi, trả về giá trị mặc định
            stats = getDefaultStats();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) {}
            }
        }
        
        return stats;
    }
    
    private LevelStats getDefaultStats() {
        LevelStats stats = new LevelStats();
        stats.currentSpirit = 100;
        stats.totalRevenue = 1500;
        stats.totalCustomersServed = 25;
        stats.realCustomersServed = 20;
        stats.ghostCustomersServed = 5;
        stats.currentMoney = 1500;
        return stats;
    }
    
    private void sendFallbackResponse(HttpServletResponse response) throws IOException {
        String jsonResponse = "{" +
            "\"success\": true, " +
            "\"levelStats\": {" +
            "\"currentSpirit\": 100, " +
            "\"totalRevenue\": 1500, " +
            "\"totalCustomersServed\": 25, " +
            "\"realCustomersServed\": 20, " +
            "\"ghostCustomersServed\": 5, " +
            "\"currentMoney\": 1500, " +
            "\"achievements\": [\"Hoàn thành màn chơi!\", \"Phục vụ 25 khách\", \"Thu về 1500$\"]" +
            "}" +
        "}";
        response.getWriter().write(jsonResponse);
    }
    
    // Inner class để lưu trữ thống kê
    private static class LevelStats {
        int currentSpirit;
        int totalRevenue;
        int totalCustomersServed;
        int realCustomersServed;
        int ghostCustomersServed;
        int currentMoney;
    }
}