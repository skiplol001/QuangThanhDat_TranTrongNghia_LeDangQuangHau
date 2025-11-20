package controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import model.KhachHang;
import model.PlayerData;
import util.DBConnection;

@WebServlet("/next-customer")
public class NextCustomerServlet extends HttpServlet {
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        try {
            // Kiểm tra nếu đã có khách hàng hiện tại
            KhachHang currentCustomer = (KhachHang) session.getAttribute("currentCustomer");
            if (currentCustomer != null) {
                response.getWriter().write("{\"success\": false, \"message\": \"Đang phục vụ khách: " + currentCustomer.getTen() + "\"}");
                return;
            }
            
            // Lấy playerData để biết playerId
            PlayerData playerData = (PlayerData) session.getAttribute("playerData");
            int playerId = (playerData != null) ? playerData.getIdNguoiChoi() : 1;
            
            // Lấy khách hàng ngẫu nhiên
            KhachHang customer = getRandomCustomer();
            
            if (customer == null) {
                response.getWriter().write("{\"success\": false, \"message\": \"Không thể tạo khách hàng\"}");
                return;
            }
            
            // Tạo vật phẩm yêu cầu ngẫu nhiên từ vật phẩm đã mở khóa
            Map<String, Integer> requestedItems = generateRandomRequestedItems(playerId);
            customer.setVatPhamYeuCau(requestedItems);
            
            // Lưu khách hàng vào session - QUAN TRỌNG: phải lưu trước khi trả về JSON
            session.setAttribute("currentCustomer", customer);
            
            // Tạo message yêu cầu
            String yeuCauMessage = createYeuCauMessage(requestedItems);
            
            // Trả về JSON response với thông tin yêu cầu
            String json = "{" +
                "\"success\": true," +
                "\"message\": \"Đã tiếp nhận khách hàng mới: " + customer.getTen() + "\"," +
                "\"customer\": {" +
                "\"ten\": \"" + escapeJson(customer.getTen()) + "\"," +
                "\"maKH\": \"" + escapeJson(customer.getMaKH()) + "\"," +
                "\"gioiTinh\": \"" + escapeJson(customer.getGioiTinh()) + "\"," +
                "\"tuoi\": " + customer.getTuoi() + "," +
                "\"laVong\": " + customer.isLaVong() + "," +
                "\"yeuCau\": \"" + escapeJson(yeuCauMessage) + "\"" +
                "}" +
                "}";
            
            response.getWriter().write(json);
            System.out.println("✅ Đã tạo và lưu khách hàng vào session: " + customer.getTen() + " - Yêu cầu: " + requestedItems);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"success\": false, \"message\": \"Lỗi server: " + e.getMessage() + "\"}");
        }
    }
    
    // Tạo yêu cầu vật phẩm ngẫu nhiên từ vật phẩm đã mở khóa
    private Map<String, Integer> generateRandomRequestedItems(int playerId) throws SQLException {
        Map<String, Integer> requestedItems = new HashMap<>();
        Random random = new Random();
        
        // Lấy danh sách vật phẩm đã mở khóa của người chơi
        List<String> unlockedItems = getUnlockedItems(playerId);
        
        if (unlockedItems.isEmpty()) {
            // Fallback: sử dụng vật phẩm mặc định
            unlockedItems = Arrays.asList("Bánh mì", "Nước suối", "Thuốc");
        }
        
        // Số lượng vật phẩm yêu cầu (1-3)
        int soLuongVatPham = random.nextInt(3) + 1;
        
        // Trộn ngẫu nhiên danh sách
        Collections.shuffle(unlockedItems);
        
        for (int i = 0; i < Math.min(soLuongVatPham, unlockedItems.size()); i++) {
            String itemName = unlockedItems.get(i);
            // Số lượng cho mỗi vật phẩm (1-3)
            int quantity = random.nextInt(3) + 1;
            requestedItems.put(itemName, quantity);
        }
        
        return requestedItems;
    }
    
    // Lấy danh sách vật phẩm đã mở khóa
    private List<String> getUnlockedItems(int playerId) throws SQLException {
        List<String> unlockedItems = new ArrayList<>();
        String sql = "SELECT Ten_SP FROM Vat_Pham_Mo_Khoa WHERE ID_Nguoi_Choi = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    unlockedItems.add(rs.getString("Ten_SP"));
                }
            }
        }
        return unlockedItems;
    }
    
    // Tạo message yêu cầu từ map
    private String createYeuCauMessage(Map<String, Integer> requestedItems) {
        if (requestedItems == null || requestedItems.isEmpty()) {
            return "Xin chào! Tôi muốn mua một vài món đồ...";
        }
        
        StringBuilder message = new StringBuilder("Xin chào! Tôi muốn mua: ");
        int count = 0;
        for (Map.Entry<String, Integer> entry : requestedItems.entrySet()) {
            message.append(entry.getValue()).append(" ").append(entry.getKey());
            if (count < requestedItems.size() - 1) {
                message.append(", ");
            }
            count++;
        }
        return message.toString();
    }
    
    private KhachHang getRandomCustomer() throws SQLException {
        // Thử lấy từ database trước
        KhachHang customer = getRandomCustomerFromDatabase();
        if (customer != null) {
            return customer;
        }
        
        // Fallback: tạo khách hàng mặc định
        return createFallbackCustomer();
    }
    
    private KhachHang getRandomCustomerFromDatabase() throws SQLException {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            
            // Thử lấy từ Khach_Hang_Tam_Thoi
            String sql = "SELECT TOP 1 Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, La_Vong FROM Khach_Hang_Tam_Thoi ORDER BY NEWID()";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                KhachHang customer = new KhachHang(
                    rs.getString("Ten_Khach_Hang"),
                    rs.getInt("Tuoi"),
                    rs.getString("Gioi_Tinh"),
                    rs.getString("Ma_KH"),
                    rs.getBoolean("La_Vong")
                );
                return customer;
            }
            
            // Thử lấy từ Khach_Hang_Goc
            sql = "SELECT TOP 1 Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh FROM Khach_Hang_Goc ORDER BY NEWID()";
            stmt.close();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                KhachHang customer = new KhachHang(
                    rs.getString("Ten_Khach_Hang"),
                    rs.getInt("Tuoi"),
                    rs.getString("Gioi_Tinh"),
                    rs.getString("Ma_KH"),
                    false
                );
                return customer;
            }
            
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (stmt != null) try { stmt.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
        
        return null;
    }
    
    private KhachHang createFallbackCustomer() {
        Random random = new Random();
        boolean isMale = random.nextBoolean();
        String ten = isMale ? "Nguyễn Văn A" : "Nguyễn Thị B";
        String gioiTinh = isMale ? "Nam" : "Nữ";
        String maKH = "KH" + (1000 + random.nextInt(9000));
        
        return new KhachHang(ten, 20 + random.nextInt(40), gioiTinh, maKH, false);
    }
    
    private String escapeJson(String input) {
        if (input == null) return "";
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
}