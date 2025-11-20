package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import util.DBConnection;

public class NguoiChoiDAO {
    
    public PlayerData loadPlayerData(int playerId) throws SQLException {
        String sql = "SELECT ID_Nguoi_Choi, Ten_Nguoi_Choi, Tien, Diem_Tinh_Than, So_Ngay_Choi FROM Nguoi_Choi WHERE ID_Nguoi_Choi = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PlayerData playerData = new PlayerData();
                    playerData.setIdNguoiChoi(rs.getInt("ID_Nguoi_Choi"));
                    playerData.setTenNguoiChoi(rs.getString("Ten_Nguoi_Choi"));
                    playerData.setTien(rs.getInt("Tien"));
                    playerData.setDiemTinhThan(rs.getInt("Diem_Tinh_Than"));
                    playerData.setSoNgayChoi(rs.getInt("So_Ngay_Choi"));
                    
                    // Load inventory
                    Map<String, Integer> inventory = getPlayerInventory(playerId);
                    playerData.setInventory(inventory);
                    
                    return playerData;
                } else {
                    // Nếu không có player, tạo mới
                    createDefaultPlayer(playerId);
                    return loadPlayerData(playerId); // Load lại sau khi tạo
                }
            }
        }
    }
    
    private Map<String, Integer> getPlayerInventory(int playerId) throws SQLException {
        Map<String, Integer> inventory = new HashMap<>();
        String sql = "SELECT Ten_SP, So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, playerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    inventory.put(rs.getString("Ten_SP"), rs.getInt("So_Luong"));
                }
            }
        }
        return inventory;
    }
    
    private void createDefaultPlayer(int playerId) throws SQLException {
        String sql = "INSERT INTO Nguoi_Choi (ID_Nguoi_Choi, Ten_Nguoi_Choi, Tien, Diem_Tinh_Than, So_Ngay_Choi) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, playerId);
            ps.setString(2, "Người Chơi " + playerId);
            ps.setInt(3, 1000);
            ps.setInt(4, 100);
            ps.setInt(5, 1);
            ps.executeUpdate();
            System.out.println("✅ Đã tạo player mới: " + playerId);
        }
    }
    
    // Method cũ để tương thích
    public Map<String, Object> getPlayerById(int playerId) throws SQLException {
        PlayerData playerData = loadPlayerData(playerId);
        Map<String, Object> player = new HashMap<>();
        player.put("idNguoiChoi", playerData.getIdNguoiChoi());
        player.put("tenNguoiChoi", playerData.getTenNguoiChoi());
        player.put("tien", playerData.getTien());
        player.put("diemTinhThan", playerData.getDiemTinhThan());
        player.put("soNgayChoi", playerData.getSoNgayChoi());
        return player;
    }
}