package controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.PlayerData;
import model.NguoiChoiDAO;
import util.DBConnection;

@WebServlet("/check-item-unlocked")
public class CheckItemUnlockedServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // ✅ FIX ENCODING
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        HttpSession session = request.getSession();
        
        try {
            String itemName = request.getParameter("itemName");
            
            System.out.println("🔓 CheckItemUnlocked Debug:");
            System.out.println("- Raw Item Name: " + itemName);
            
            // ✅ FIX ENCODING ISSUE
            if (itemName != null) {
                // Decode URL encoded characters
                itemName = URLDecoder.decode(itemName, "UTF-8");
                System.out.println("- Decoded Item Name: " + itemName);
            }
            
            // ✅ GET PLAYER FROM SESSION OR DATABASE
            PlayerData player = (PlayerData) session.getAttribute("player");
            
            if (player == null) {
                System.out.println("⚠️ Player not in session, trying to load from database...");
                Integer playerId = (Integer) session.getAttribute("playerId");
                if (playerId == null) {
                    playerId = 1; // Default fallback
                }
                NguoiChoiDAO dao = new NguoiChoiDAO();
                player = dao.loadPlayerData(playerId);
                
                if (player != null) {
                    session.setAttribute("player", player);
                    System.out.println("✅ Loaded player from database: " + player.getIdNguoiChoi());
                }
            }
            
            if (player == null || itemName == null) {
                System.out.println("❌ Player or itemName is null");
                response.getWriter().write("{\"unlocked\": false}");
                return;
            }
            
            int playerId = player.getIdNguoiChoi();
            boolean isUnlocked = isItemUnlocked(playerId, itemName);
            
            System.out.println("✅ Check result - Player: " + playerId + ", Item: " + itemName + ", Unlocked: " + isUnlocked);
            
            response.getWriter().write("{\"unlocked\": " + isUnlocked + "}");
            
        } catch (Exception e) {
            System.err.println("❌ Error in CheckItemUnlockedServlet: " + e.getMessage());
            e.printStackTrace();
            response.getWriter().write("{\"unlocked\": false}");
        }
    }
    
    private boolean isItemUnlocked(int playerId, String itemName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Vat_Pham_Mo_Khoa WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
        try (var conn = DBConnection.getConnection();
             var ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            ps.setString(2, itemName);
            var rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}