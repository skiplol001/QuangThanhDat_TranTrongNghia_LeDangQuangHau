package model;

import java.sql.*;
import java.util.*;
import util.DBConnection;

public class VatPhamDAO {
    
    public List<Item> getAllAvailableItems() throws SQLException {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT Ten_SP, Gia_Ban, Gia_Mo_Khoa FROM Vat_Pham"; 
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                String tenSP = rs.getString("Ten_SP");
                int giaBan = rs.getInt("Gia_Ban");
                int giaMoKhoa = rs.getInt("Gia_Mo_Khoa");
                
                Item item = new Item(tenSP, giaBan, giaMoKhoa);
                items.add(item);
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi tải danh sách Vật phẩm: " + e.getMessage());
            throw e;
        }
        return items;
    }

    public List<Item> getAllItems() throws SQLException {
        return getAllAvailableItems();
    }

    public List<String> getUnlockedItems(int playerId) throws SQLException {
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

    public boolean muaVatPham(int idNguoiChoi, String tenSP) throws SQLException {
        Connection conn = null;
        PreparedStatement psCheck = null;
        PreparedStatement psUpdateMoney = null;
        PreparedStatement psUpdateKho = null;
        PreparedStatement psInsertKho = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String sqlCheck = "SELECT Gia_Ban FROM Vat_Pham WHERE Ten_SP = ?";
            psCheck = conn.prepareStatement(sqlCheck);
            psCheck.setString(1, tenSP);
            rs = psCheck.executeQuery();
            
            if (!rs.next()) {
                return false;
            }
            int giaBan = rs.getInt("Gia_Ban");

            String sqlCheckMoney = "SELECT Tien FROM Nguoi_Choi WHERE ID_Nguoi_Choi = ?";
            PreparedStatement psCheckMoney = conn.prepareStatement(sqlCheckMoney);
            psCheckMoney.setInt(1, idNguoiChoi);
            ResultSet rsMoney = psCheckMoney.executeQuery();
            
            if (!rsMoney.next() || rsMoney.getInt("Tien") < giaBan) {
                return false;
            }

            String sqlUpdateMoney = "UPDATE Nguoi_Choi SET Tien = Tien - ? WHERE ID_Nguoi_Choi = ?";
            psUpdateMoney = conn.prepareStatement(sqlUpdateMoney);
            psUpdateMoney.setInt(1, giaBan);
            psUpdateMoney.setInt(2, idNguoiChoi);
            psUpdateMoney.executeUpdate();

            String sqlCheckKho = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
            PreparedStatement psCheckKho = conn.prepareStatement(sqlCheckKho);
            psCheckKho.setInt(1, idNguoiChoi);
            psCheckKho.setString(2, tenSP);
            ResultSet rsKho = psCheckKho.executeQuery();
            
            if (rsKho.next()) {
                String sqlUpdateKho = "UPDATE Kho_Do SET So_Luong = So_Luong + 1 WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
                psUpdateKho = conn.prepareStatement(sqlUpdateKho);
                psUpdateKho.setInt(1, idNguoiChoi);
                psUpdateKho.setString(2, tenSP);
                psUpdateKho.executeUpdate();
            } else {
                String sqlInsertKho = "INSERT INTO Kho_Do (ID_Nguoi_Choi, Ten_SP, So_Luong) VALUES (?, ?, 1)";
                psInsertKho = conn.prepareStatement(sqlInsertKho);
                psInsertKho.setInt(1, idNguoiChoi);
                psInsertKho.setString(2, tenSP);
                psInsertKho.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            System.err.println("Lỗi khi mua vật phẩm: " + e.getMessage());
            throw e;
        } finally {
            if (rs != null) try { rs.close(); } catch (SQLException e) {}
            if (psCheck != null) try { psCheck.close(); } catch (SQLException e) {}
            if (psUpdateMoney != null) try { psUpdateMoney.close(); } catch (SQLException e) {}
            if (psUpdateKho != null) try { psUpdateKho.close(); } catch (SQLException e) {}
            if (psInsertKho != null) try { psInsertKho.close(); } catch (SQLException e) {}
            if (conn != null) try { conn.close(); } catch (SQLException e) {}
        }
    }

    public int getPlayerMoney(int idNguoiChoi) throws SQLException {
        String sql = "SELECT Tien FROM Nguoi_Choi WHERE ID_Nguoi_Choi = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idNguoiChoi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("Tien") : 0;
            }
        }
    }

    public int getItemStock(int idNguoiChoi, String tenSP) throws SQLException {
        String sql = "SELECT So_Luong FROM Kho_Do WHERE ID_Nguoi_Choi = ? AND Ten_SP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idNguoiChoi);
            ps.setString(2, tenSP);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("So_Luong") : 0;
            }
        }
    }
}