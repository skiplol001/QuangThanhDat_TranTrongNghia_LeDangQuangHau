package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLDecoder;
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
import model.PlayerData;
import model.NguoiChoiDAO;
import model.VatPhamDAO;
import util.DBConnection;

@WebServlet("/buy-item")
public class MuaHangServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        System.out.println("=== 🛒 BUY ITEM SERVLET ĐƯỢC GỌI ===");
        
        // ✅ FIX ENCODING
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            HttpSession session = request.getSession();
            
            String itemName = request.getParameter("itemName");
            
            // ✅ FIX ENCODING ISSUE
            if (itemName != null) {
                itemName = URLDecoder.decode(itemName, "UTF-8");
            }
            
            System.out.println("🔍 Buy Item Debug:");
            System.out.println("- Decoded Item Name: " + itemName);
            
            // ✅ Lấy PlayerData từ session
            PlayerData playerData = (PlayerData) session.getAttribute("player");
            
            // ✅ XỬ LÝ KHI PLAYERDATA KHÔNG CÓ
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
                    System.out.println("✅ Loaded player from database: " + playerData.getIdNguoiChoi());
                } else {
                    String errorJson = "{\"success\":false,\"message\":\"Người chơi không tồn tại\"}";
                    out.print(errorJson);
                    return;
                }
            }
            
            System.out.println("- Player ID: " + playerData.getIdNguoiChoi());
            System.out.println("- Player Money: " + playerData.getTien());
            
            if (itemName == null || itemName.trim().isEmpty()) {
                System.out.println("❌ Item name is null or empty");
                String errorJson = "{\"success\":false,\"message\":\"Tên vật phẩm không hợp lệ\"}";
                out.print(errorJson);
                return;
            }
            
            // ✅ QUAN TRỌNG: KIỂM TRA VẬT PHẨM ĐÃ MỞ KHÓA CHƯA
            if (!isItemUnlocked(playerData.getIdNguoiChoi(), itemName)) {
                System.out.println("❌ Vật phẩm chưa được mở khóa: " + itemName);
                String errorJson = "{\"success\":false,\"message\":\"Vật phẩm chưa được mở khóa. Vui lòng mở khóa trước khi mua.\"}";
                out.print(errorJson);
                return;
            }
            
            VatPhamDAO vatPhamDAO = new VatPhamDAO();
            boolean success = vatPhamDAO.muaVatPham(playerData.getIdNguoiChoi(), itemName);
            
            if (success) {
                // ✅ Cập nhật PlayerData trong session
                int newMoney = vatPhamDAO.getPlayerMoney(playerData.getIdNguoiChoi());
                playerData.setTien(newMoney);
                session.setAttribute("player", playerData);
                
                int newStock = vatPhamDAO.getItemStock(playerData.getIdNguoiChoi(), itemName);
                
                String successJson = String.format(
                    "{\"success\":true,\"newMoney\":%d,\"newStock\":%d,\"message\":\"Mua hàng thành công!\"}",
                    newMoney, newStock
                );
                System.out.println("✅ Mua hàng thành công!");
                System.out.println("📤 Sending JSON: " + successJson);
                out.print(successJson);
                
            } else {
                String errorJson = "{\"success\":false,\"message\":\"Không đủ tiền hoặc vật phẩm không tồn tại\"}";
                System.out.println("❌ Mua hàng thất bại - Không đủ tiền hoặc vật phẩm không tồn tại");
                System.out.println("📤 Sending JSON: " + errorJson);
                out.print(errorJson);
            }
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi trong servlet: " + e.getMessage());
            e.printStackTrace();
            String errorJson = "{\"success\":false,\"message\":\"Lỗi server\"}";
            out.print(errorJson);
        }
        
        System.out.println("=== 🛒 SERVLET KẾT THÚC ===");
    }
    
    // ✅ THÊM PHƯƠNG THỨC KIỂM TRA MỞ KHÓA
    private boolean isItemUnlocked(int playerId, String itemName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Vat_Pham_Mo_Khoa WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, playerId);
            ps.setString(2, itemName);
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                System.out.println("🔓 Kiểm tra mở khóa - Player: " + playerId + ", Item: " + itemName + ", Unlocked: " + (count > 0));
                return count > 0;
            }
        }
        return false;
    }
}