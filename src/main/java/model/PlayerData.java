package model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PlayerData {
    private int idNguoiChoi;
    private String tenNguoiChoi;
    private int tien;
    private int diemTinhThan;
    private int soNgayChoi;
    private Map<String, Integer> inventory = new HashMap<>();
    private Set<String> unlockedItems = new HashSet<>();
    
    // Constructor
    public PlayerData() {}
    
    public PlayerData(int idNguoiChoi, String tenNguoiChoi, int tien, int diemTinhThan, int soNgayChoi) {
        this.idNguoiChoi = idNguoiChoi;
        this.tenNguoiChoi = tenNguoiChoi;
        this.tien = tien;
        this.diemTinhThan = diemTinhThan;
        this.soNgayChoi = soNgayChoi;
    }
    
    // Getters and Setters
    public int getIdNguoiChoi() {
        return idNguoiChoi;
    }
    
    public void setIdNguoiChoi(int idNguoiChoi) {
        this.idNguoiChoi = idNguoiChoi;
    }
    
    public String getTenNguoiChoi() {
        return tenNguoiChoi;
    }
    
    public void setTenNguoiChoi(String tenNguoiChoi) {
        this.tenNguoiChoi = tenNguoiChoi;
    }
    
    public int getTien() {
        return tien;
    }
    
    public void setTien(int tien) {
        this.tien = tien;
    }
    
    public int getDiemTinhThan() {
        return diemTinhThan;
    }
    
    public void setDiemTinhThan(int diemTinhThan) {
        this.diemTinhThan = diemTinhThan;
    }
    
    public int getSoNgayChoi() {
        return soNgayChoi;
    }
    
    public void setSoNgayChoi(int soNgayChoi) {
        this.soNgayChoi = soNgayChoi;
    }
    
    public Map<String, Integer> getInventory() {
        return inventory;
    }
    
    public void setInventory(Map<String, Integer> inventory) {
        this.inventory = inventory;
    }
    
    public Set<String> getUnlockedItems() {
        return unlockedItems;
    }
    
    public void setUnlockedItems(Set<String> unlockedItems) {
        this.unlockedItems = unlockedItems;
    }
    
    @Override
    public String toString() {
        return "PlayerData{" +
                "idNguoiChoi=" + idNguoiChoi +
                ", tenNguoiChoi='" + tenNguoiChoi + '\'' +
                ", tien=" + tien +
                ", diemTinhThan=" + diemTinhThan +
                ", soNgayChoi=" + soNgayChoi +
                ", inventory=" + inventory +
                '}';
    }
}