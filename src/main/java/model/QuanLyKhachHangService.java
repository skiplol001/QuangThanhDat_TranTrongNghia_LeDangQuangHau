package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import util.DBConnection;

public class QuanLyKhachHangService {
    private KhachHang khachHangHienTai;
    private final QuanLyKhachHang quanLyKH;
    private final Random random;
    private List<String> danhSachVatPham;
    private Map<String, Integer> giaVatPham;
    private Map<String, Item> itemData;
    private List<String> vatPhamDaMoKhoa;
    private int playerId;

    public QuanLyKhachHangService(int playerId) {
        this.quanLyKH = new QuanLyKhachHang();
        this.random = new Random();
        this.danhSachVatPham = new ArrayList<>();
        this.giaVatPham = new HashMap<>();
        this.itemData = new HashMap<>();
        this.vatPhamDaMoKhoa = new ArrayList<>();
        this.playerId = playerId;
        taiDanhSachVatPhamTuDatabase();
        taiVatPhamDaMoKhoa();
    }

    // Tải vật phẩm đã mở khóa của người chơi từ database
    private void taiVatPhamDaMoKhoa() {
        String sql = "SELECT Ten_SP FROM Vat_Pham_Mo_Khoa WHERE ID_Nguoi_Choi = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, playerId);
            ResultSet rs = pstmt.executeQuery();
            
            vatPhamDaMoKhoa.clear();
            
            while (rs.next()) {
                String tenVatPham = rs.getString("Ten_SP");
                vatPhamDaMoKhoa.add(tenVatPham);
            }
            
            System.out.println("✅ Loaded " + vatPhamDaMoKhoa.size() + " unlocked items for player " + playerId);
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi load vật phẩm đã mở khóa: " + e.getMessage());
            // Khởi tạo dữ liệu mặc định
            vatPhamDaMoKhoa.addAll(Arrays.asList("Bánh mì", "Nước suối", "Thuốc"));
        }
    }

    // Tạo yêu cầu ngẫu nhiên từ vật phẩm đã mở khóa
    private Map<String, Integer> generateRandomYeuCauMap() {
        Map<String, Integer> requiredItems = new HashMap<>();

        if (vatPhamDaMoKhoa.isEmpty()) {
            System.out.println("⚠️ Không có vật phẩm nào đã mở khóa");
            return requiredItems;
        }

        // Số lượng vật phẩm yêu cầu (1-3)
        int soLuongVatPham = random.nextInt(3) + 1;
        
        // Trộn ngẫu nhiên danh sách vật phẩm đã mở khóa
        List<String> shuffledItems = new ArrayList<>(vatPhamDaMoKhoa);
        Collections.shuffle(shuffledItems);

        for (int i = 0; i < Math.min(soLuongVatPham, shuffledItems.size()); i++) {
            String vatPham = shuffledItems.get(i);
            // Số lượng cho mỗi vật phẩm (1-3)
            int quantity = random.nextInt(3) + 1;
            requiredItems.put(vatPham, quantity);
        }

        System.out.println("🎯 Yêu cầu khách hàng: " + requiredItems);
        return requiredItems;
    }

    // Tạo khách hàng mới với yêu cầu ngẫu nhiên
    public KhachHang taoKhachHangMoi() {
        try {
            KhachHangDAO khachHangDAO = new KhachHangDAO();
            KhachHang khachMoi = khachHangDAO.getRandomCustomer();
            if (khachMoi != null) {
                khachMoi.setVatPhamYeuCau(generateRandomYeuCauMap());
                this.khachHangHienTai = khachMoi;
                
                System.out.println("✅ Đã tạo khách hàng mới: " + khachMoi.getTen() + 
                                 " (Mã: " + khachMoi.getMaKH() + 
                                 ", Vong: " + khachMoi.isLaVong() + 
                                 ", Yêu cầu: " + khachMoi.getVatPhamYeuCau() + ")");
                
                return khachMoi;
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi tạo khách hàng mới: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // Kiểm tra inventory trong database
    public String kiemTraDuVatPham() {
        if (khachHangHienTai == null) {
            return "Chưa có khách hàng";
        }

        Map<String, Integer> requiredItems = khachHangHienTai.getVatPhamYeuCau();
        StringBuilder missingItems = new StringBuilder();

        try (Connection conn = DBConnection.getConnection()) {
            for (Map.Entry<String, Integer> entry : requiredItems.entrySet()) {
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
                        missingItems.append("Thiếu ").append(missing).append(" ").append(itemName).append("\n");
                    }
                }
            }
        } catch (SQLException e) {
            return "Lỗi kiểm tra kho: " + e.getMessage();
        }

        if (missingItems.length() == 0) {
            return "Bạn có đủ vật phẩm! Có thể bán.";
        } else {
            return "Vật phẩm thiếu:\n" + missingItems.toString();
        }
    }

    // Các method còn lại giữ nguyên
    private void taiDanhSachVatPhamTuDatabase() {
        String sql = "SELECT Ten_SP, Gia_Ban, Gia_Mo_Khoa FROM Vat_Pham";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql); 
             ResultSet rs = pstmt.executeQuery()) { 
            
            danhSachVatPham.clear();
            giaVatPham.clear();
            itemData.clear();
            
            while (rs.next()) {
                String tenVatPham = rs.getString("Ten_SP");
                int giaBan = rs.getInt("Gia_Ban");
                int giaMoKhoa = rs.getInt("Gia_Mo_Khoa");
                
                Item item = new Item(tenVatPham, giaBan, giaMoKhoa);
                
                danhSachVatPham.add(tenVatPham);
                giaVatPham.put(tenVatPham, giaBan);
                itemData.put(tenVatPham, item);
            }
            
            System.out.println("✅ Loaded " + danhSachVatPham.size() + " items from database");
            
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi load vật phẩm từ database: " + e.getMessage());
            initVatPhamMacDinh();
        }
    }

    private void initVatPhamMacDinh() {
        List<Item> defaultItems = Arrays.asList(
            new Item("Bánh mì", 50, 0),
            new Item("Nước suối", 30, 0),
            new Item("Thuốc", 100, 500),
            new Item("Snack", 20, 300),
            new Item("Cà phê", 80, 400),
            new Item("Bánh ngọt", 60, 350)
        );

        for (Item item : defaultItems) {
            danhSachVatPham.add(item.getTenSP());
            giaVatPham.put(item.getTenSP(), item.getGiaBan());
            itemData.put(item.getTenSP(), item);
        }
        
        System.out.println("✅ Initialized " + defaultItems.size() + " default items");
    }

    public String layYeuCauKhachHangHienTai() {
        if (khachHangHienTai == null) {
            return "Chưa có yêu cầu";
        }
        StringBuilder yeuCau = new StringBuilder("Tôi muốn mua: ");
        Map<String, Integer> vatPham = khachHangHienTai.getVatPhamYeuCau();
        int count = 0;
        for (Map.Entry<String, Integer> entry : vatPham.entrySet()) {
            yeuCau.append(entry.getValue()).append(" ").append(entry.getKey());
            if (count < vatPham.size() - 1) {
                yeuCau.append(", ");
            }
            count++;
        }
        return yeuCau.toString();
    }

    public void setKhachHangHienTai(KhachHang khachHang) {
        this.khachHangHienTai = khachHang;
    }

    public KhachHang getKhachHangHienTai() {
        return this.khachHangHienTai;
    }

    public boolean xuLyBanHang(boolean quyetDinhBan, Map<String, Integer> inventory, PlayerData playerData) {
        // Method này không còn được sử dụng trực tiếp, logic đã chuyển sang Servlet
        return false;
    }

    public int getGiaVatPham(String tenVatPham) {
        return giaVatPham.getOrDefault(tenVatPham, 50);
    }

    public Item getItem(String tenVatPham) {
        return itemData.get(tenVatPham);
    }

    public List<String> getDanhSachVatPham() {
        return new ArrayList<>(danhSachVatPham);
    }

    public Map<String, Integer> getGiaVatPhamMap() {
        return new HashMap<>(giaVatPham);
    }
    
    public Map<String, Item> getItemDataMap() {
        return new HashMap<>(itemData);
    }
    
    public List<String> getVatPhamDaMoKhoa() {
        return new ArrayList<>(vatPhamDaMoKhoa);
    }
}