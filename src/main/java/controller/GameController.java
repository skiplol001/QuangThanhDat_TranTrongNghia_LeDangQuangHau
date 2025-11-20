package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.NguoiChoiDAO;
import model.VatPhamDAO;
import model.KhachHangDAO;
import model.PlayerData;
import model.KhachHang;
import model.Item;
import util.DBConnection;

@WebServlet(name = "GameController", urlPatterns = {"/game"})
public class GameController extends HttpServlet {

    private NguoiChoiDAO nguoiChoiDAO;
    private VatPhamDAO vatPhamDAO;
    private KhachHangDAO khachHangDAO;
    private boolean databaseConnected = false;

    @Override
    public void init() throws ServletException {
        System.out.println("Đang khởi tạo GameController...");
        try {
            Connection testConn = DBConnection.getConnection();
            if (testConn != null) {
                System.out.println("Kết nối database thành công! ✅");
                testConn.close();
                this.databaseConnected = true;
                this.nguoiChoiDAO = new NguoiChoiDAO();
                this.vatPhamDAO = new VatPhamDAO();
                this.khachHangDAO = new KhachHangDAO();
                System.out.println("Khởi tạo GameController và các DAO thành công!");
            } else {
                System.out.println("LỖI KHỞI TẠO: Kết nối database thất bại! ❌");
                this.databaseConnected = false;
            }
        } catch (Exception e) {
            System.err.println("Lỗi nghiêm trọng khi khởi tạo GameController: " + e.getMessage());
            e.printStackTrace();
            this.databaseConnected = false;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Integer playerId = (Integer) session.getAttribute("playerId");

        if (playerId == null) {
            playerId = 1;
            session.setAttribute("playerId", playerId);
        }

        if (!databaseConnected) {
            request.setAttribute("errorMessage", "LỖI KẾT NỐI DB: Dữ liệu game có thể bị thiếu hoặc sai lệch.");
        }

        PlayerData playerData = null;
        List<Item> availableItems = Collections.emptyList();
        List<KhachHang> customerProfiles = Collections.emptyList();
        KhachHang currentCustomer = null;

        try {
            if (databaseConnected) {
                playerData = nguoiChoiDAO.loadPlayerData(playerId);
                System.out.println("✅ Đã load dữ liệu người chơi: " + (playerData != null ? playerData.getTenNguoiChoi() : "null"));
                
                availableItems = vatPhamDAO.getAllAvailableItems();
                System.out.println("✅ Đã load danh sách vật phẩm: " + availableItems.size() + " items");
                
                List<Item> allItems = vatPhamDAO.getAllItems();
                request.setAttribute("allItems", allItems);
                System.out.println("✅ Đã load tất cả vật phẩm: " + allItems.size() + " items");
                
                // QUAN TRỌNG: Load danh sách vật phẩm đã mở khóa
                List<String> unlockedItems = getUnlockedItems(playerId);
                request.setAttribute("unlockedItems", unlockedItems);
                System.out.println("✅ Đã load vật phẩm đã mở khóa: " + unlockedItems.size() + " items");
                System.out.println("📦 Vật phẩm đã mở khóa: " + unlockedItems);
                
                customerProfiles = khachHangDAO.getAllKhachHangGoc();
                System.out.println("✅ Đã load danh sách khách hàng gốc: " + customerProfiles.size() + " khách");
                
                if (customerProfiles != null && !customerProfiles.isEmpty()) {
                    currentCustomer = customerProfiles.get(0); 
                    System.out.println("✅ Khách hàng hiện tại: " + currentCustomer.getTen());
                } else {
                    System.out.println("⚠️ Danh sách khách hàng gốc đang RỖNG");
                    currentCustomer = null;
                }
            } else {
                System.out.println("❌ Bỏ qua tải dữ liệu game do lỗi kết nối DB");
            }

            request.setAttribute("player", playerData);
            request.setAttribute("currentCustomer", currentCustomer); 
            request.setAttribute("customerProfiles", customerProfiles);
            request.setAttribute("availableItems", availableItems);
            
            if (playerData != null && playerData.getInventory() != null) {
                request.setAttribute("inventory", playerData.getInventory());
            } else {
                request.setAttribute("inventory", Collections.emptyMap()); 
            }

            request.setAttribute("databaseConnected", databaseConnected);
            request.getRequestDispatcher("/game.jsp").forward(request, response);

        } catch (Exception e) {
            System.err.println("❌ Lỗi xử lý game khi tải dữ liệu: " + e.getMessage());
            e.printStackTrace();
            request.setAttribute("errorMessage", "Lỗi dữ liệu game: " + e.getMessage());
            request.getRequestDispatcher("/game.jsp").forward(request, response);
        }
    }

    // THÊM PHƯƠNG THỨC QUAN TRỌNG: Lấy danh sách vật phẩm đã mở khóa
    private List<String> getUnlockedItems(int playerId) throws SQLException {
        List<String> unlockedItems = new ArrayList<>();
        String sql = "SELECT Ten_SP FROM Vat_Pham_Mo_Khoa WHERE ID_Nguoi_Choi = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                unlockedItems.add(rs.getString("Ten_SP"));
            }
        }
        return unlockedItems;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        System.out.println("🎯 Xử lý hành động game: " + action);

        boolean isAjax = "buy-item".equals(action) || "bargain".equals(action) 
                        || "unlock-item".equals(action) || "haggle-item".equals(action);
        
        if (isAjax) {
            handleAjaxAction(request, response, action);
        } else {
            handleFormAction(request, response, action);
            doGet(request, response);
        }
    }

    private void handleFormAction(HttpServletRequest request, HttpServletResponse response, String action) {
        try {
            HttpSession session = request.getSession();
            Integer playerId = (Integer) session.getAttribute("playerId");

            switch (action) {
                case "next_customer":
                    handleNextCustomer(session);
                    break;
                case "sell_item":
                    handleSellItem(playerId, session);
                    break;
                case "reject_customer":
                    handleRejectCustomer(session);
                    break;
                default:
                    System.out.println("⚠️ Action không xác định: " + action);
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi xử lý form action: " + e.getMessage());
        }
    }

    private void handleAjaxAction(HttpServletRequest request, HttpServletResponse response, String action) 
            throws IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            HttpSession session = request.getSession();
            Integer playerId = (Integer) session.getAttribute("playerId");

            if (playerId == null) {
                out.print("{\"success\":false,\"message\":\"Chưa đăng nhập\"}");
                return;
            }

            switch (action) {
                case "buy-item":
                    handleBuyItem(playerId, request, out);
                    break;
                case "bargain":
                    handleBargain(playerId, request, out);
                    break;
                case "unlock-item":
                    handleUnlockItem(playerId, request, out);
                    break;
                case "haggle-item":
                    handleHaggleItem(playerId, request, out);
                    break;
                default:
                    out.print("{\"success\":false,\"message\":\"Action không hợp lệ\"}");
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi AJAX action: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Lỗi server: " + e.getMessage() + "\"}");
        }
    }

    private void handleNextCustomer(HttpSession session) {
        try {
            List<KhachHang> allCustomers = khachHangDAO.getAllKhachHangGoc();
            if (allCustomers != null && !allCustomers.isEmpty()) {
                KhachHang current = (KhachHang) session.getAttribute("currentCustomer");
                int currentIndex = 0;
                
                if (current != null) {
                    for (int i = 0; i < allCustomers.size(); i++) {
                        if (allCustomers.get(i).getMaKH().equals(current.getMaKH())) {
                            currentIndex = i;
                            break;
                        }
                    }
                }
                
                int nextIndex = (currentIndex + 1) % allCustomers.size();
                KhachHang nextCustomer = allCustomers.get(nextIndex);
                session.setAttribute("currentCustomer", nextCustomer);
                System.out.println("🔄 Đã chuyển sang khách hàng: " + nextCustomer.getTen());
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi next customer: " + e.getMessage());
        }
    }

    private void handleSellItem(Integer playerId, HttpSession session) {
        try {
            KhachHang currentCustomer = (KhachHang) session.getAttribute("currentCustomer");
            System.out.println("💰 Bán hàng cho: " + (currentCustomer != null ? currentCustomer.getTen() : "null"));
        } catch (Exception e) {
            System.err.println("❌ Lỗi bán hàng: " + e.getMessage());
        }
    }

    private void handleRejectCustomer(HttpSession session) {
        try {
            session.removeAttribute("currentCustomer");
            System.out.println("❌ Đã từ chối khách hàng");
        } catch (Exception e) {
            System.err.println("❌ Lỗi từ chối khách: " + e.getMessage());
        }
    }

    private void handleBuyItem(Integer playerId, HttpServletRequest request, PrintWriter out) {
        try {
            String itemName = request.getParameter("itemName");
            System.out.println("🛒 AJAX Buy Item - Player: " + playerId + ", Item: " + itemName);

            // KIỂM TRA XEM VẬT PHẨM ĐÃ MỞ KHÓA CHƯA
            if (!isItemUnlocked(playerId, itemName)) {
                out.print("{\"success\":false,\"message\":\"Vật phẩm chưa được mở khóa. Vui lòng mở khóa trước khi mua.\"}");
                return;
            }

            boolean success = vatPhamDAO.muaVatPham(playerId, itemName);
            
            if (success) {
                int newMoney = vatPhamDAO.getPlayerMoney(playerId);
                out.print("{\"success\":true,\"newMoney\":" + newMoney + ",\"message\":\"Mua hàng thành công!\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Không đủ tiền hoặc vật phẩm không tồn tại\"}");
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi buy item: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Lỗi server: " + e.getMessage() + "\"}");
        }
    }

    private void handleBargain(Integer playerId, HttpServletRequest request, PrintWriter out) {
        try {
            String itemName = request.getParameter("itemName");
            String discountPercent = request.getParameter("discountPercent");
            
            System.out.println("💬 AJAX Bargain - Player: " + playerId + ", Item: " + itemName + ", Discount: " + discountPercent + "%");

            int discount = Integer.parseInt(discountPercent);
            boolean success = Math.random() * 100 < (50 - discount * 0.5);
            
            if (success) {
                out.print("{\"status\":\"success\",\"message\":\"Mặc cả thành công! Giảm " + discount + "%\"}");
            } else {
                out.print("{\"status\":\"failed\",\"message\":\"Mặc cả thất bại! Chủ cửa hàng không đồng ý.\"}");
            }
        } catch (Exception e) {
            System.err.println("❌ Lỗi bargain: " + e.getMessage());
            out.print("{\"status\":\"error\",\"message\":\"Lỗi server: " + e.getMessage() + "\"}");
        }
    }

    private void handleUnlockItem(Integer playerId, HttpServletRequest request, PrintWriter out) {
        try {
            String itemName = request.getParameter("itemName");
            System.out.println("🔓 AJAX Unlock Item - Player: " + playerId + ", Item: " + itemName);

            if (isItemUnlocked(playerId, itemName)) {
                out.print("{\"success\":false,\"message\":\"Vật phẩm đã được mở khóa trước đó\"}");
                return;
            }

            int unlockPrice = getUnlockPrice(itemName);
            if (unlockPrice == -1) {
                out.print("{\"success\":false,\"message\":\"Vật phẩm không tồn tại\"}");
                return;
            }

            int currentMoney = vatPhamDAO.getPlayerMoney(playerId);
            if (currentMoney < unlockPrice) {
                out.print("{\"success\":false,\"message\":\"Không đủ tiền để mở khóa\"}");
                return;
            }

            boolean success = unlockItemForPlayer(playerId, itemName, unlockPrice);
            
            if (success) {
                int newMoney = currentMoney - unlockPrice;
                out.print(String.format(
                    "{\"success\":true,\"message\":\"Mở khóa thành công %s!\",\"newMoney\":%d,\"itemName\":\"%s\"}",
                    itemName, newMoney, itemName
                ));
            } else {
                out.print("{\"success\":false,\"message\":\"Lỗi khi mở khóa vật phẩm\"}");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi unlock item: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Lỗi server: " + e.getMessage() + "\"}");
        }
    }

    private void handleHaggleItem(Integer playerId, HttpServletRequest request, PrintWriter out) {
        try {
            String itemName = request.getParameter("itemName");
            String discountAmountStr = request.getParameter("discountAmount");
            
            System.out.println("🤝 AJAX Haggle - Player: " + playerId + ", Item: " + itemName + ", Discount: " + discountAmountStr + "$");

            // KIỂM TRA XEM VẬT PHẨM ĐÃ MỞ KHÓA CHƯA
            if (!isItemUnlocked(playerId, itemName)) {
                out.print("{\"success\":false,\"message\":\"Vật phẩm chưa được mở khóa. Vui lòng mở khóa trước khi mặc cả.\"}");
                return;
            }

            int discountAmount = Integer.parseInt(discountAmountStr);
            HaggleResult result = processHaggle(playerId, itemName, discountAmount);
            
            if (result.isSuccess()) {
                out.print(String.format(
                    "{\"success\":true,\"message\":\"%s\",\"newMoney\":%d,\"discount\":%d}",
                    result.getMessage(), result.getNewMoney(), discountAmount
                ));
            } else {
                out.print(String.format(
                    "{\"success\":false,\"message\":\"%s\"}", result.getMessage()
                ));
            }
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi haggle item: " + e.getMessage());
            out.print("{\"success\":false,\"message\":\"Lỗi server: " + e.getMessage() + "\"}");
        }
    }

    private boolean isItemUnlocked(int playerId, String itemName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Vat_Pham_Mo_Khoa WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, playerId);
            ps.setString(2, itemName);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private int getUnlockPrice(String itemName) throws SQLException {
        String sql = "SELECT Gia_Mo_Khoa FROM Vat_Pham WHERE Ten_SP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemName);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt("Gia_Mo_Khoa") : -1;
        }
    }

    private boolean unlockItemForPlayer(int playerId, String itemName, int unlockPrice) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlUpdateMoney = "UPDATE Nguoi_Choi SET Tien = Tien - ? WHERE ID_Nguoi_Choi = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateMoney)) {
                ps.setInt(1, unlockPrice);
                ps.setInt(2, playerId);
                ps.executeUpdate();
            }

            String sqlInsertUnlock = "INSERT INTO Vat_Pham_Mo_Khoa (ID_Nguoi_Choi, Ten_SP) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsertUnlock)) {
                ps.setInt(1, playerId);
                ps.setString(2, itemName);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    private HaggleResult processHaggle(int playerId, String itemName, int discountAmount) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);
            
            String sqlItem = "SELECT Gia_Ban FROM Vat_Pham WHERE Ten_SP = ?";
            int originalPrice;
            try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                ps.setString(1, itemName);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    return new HaggleResult(false, "Vật phẩm không tồn tại", vatPhamDAO.getPlayerMoney(playerId));
                }
                originalPrice = rs.getInt("Gia_Ban");
            }
            
            int maxDiscount = (int) (originalPrice * 0.5);
            if (discountAmount <= 0 || discountAmount > maxDiscount) {
                return new HaggleResult(false, 
                    String.format("Số tiền giảm phải từ 1 đến %d$", maxDiscount), 
                    vatPhamDAO.getPlayerMoney(playerId));
            }
            
            double successRate = calculateSuccessRate(discountAmount, maxDiscount);
            boolean isSuccessful = Math.random() * 100 <= successRate;
            
            if (isSuccessful) {
                int newPrice = originalPrice - discountAmount;
                int currentMoney = vatPhamDAO.getPlayerMoney(playerId);
                
                if (currentMoney < newPrice) {
                    return new HaggleResult(false, "Không đủ tiền mua vật phẩm", currentMoney);
                }
                
                String sqlUpdateMoney = "UPDATE Nguoi_Choi SET Tien = Tien - ? WHERE ID_Nguoi_Choi = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateMoney)) {
                    ps.setInt(1, newPrice);
                    ps.setInt(2, playerId);
                    ps.executeUpdate();
                }
                
                addItemToInventory(conn, playerId, itemName);
                
                conn.commit();
                
                return new HaggleResult(true, 
                    String.format("Mặc cả thành công! Bạn đã mua %s với giá %d$ (tiết kiệm %d$)", 
                                 itemName, newPrice, discountAmount),
                    currentMoney - newPrice);
                
            } else {
                conn.commit();
                return new HaggleResult(false, 
                    "Mặc cả thất bại! Khách hàng không đồng ý với mức giá này", 
                    vatPhamDAO.getPlayerMoney(playerId));
            }
            
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }
    
    private double calculateSuccessRate(int discountAmount, int maxDiscount) {
        double ratio = (double) discountAmount / maxDiscount;
        return 80 - (ratio * 70);
    }
    
    private void addItemToInventory(Connection conn, int playerId, String itemName) throws SQLException {
        String sqlCheck = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCheck)) {
            ps.setInt(1, playerId);
            ps.setString(2, itemName);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                String sqlUpdate = "UPDATE Kho_Do SET So_Luong = So_Luong + 1 WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                    psUpdate.setInt(1, playerId);
                    psUpdate.setString(2, itemName);
                    psUpdate.executeUpdate();
                }
            } else {
                String sqlInsert = "INSERT INTO Kho_Do (ID_Nguoi_Choi, Ten_SP, So_Luong) VALUES (?, ?, 1)";
                try (PreparedStatement psInsert = conn.prepareStatement(sqlInsert)) {
                    psInsert.setInt(1, playerId);
                    psInsert.setString(2, itemName);
                    psInsert.executeUpdate();
                }
            }
        }
    }
    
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