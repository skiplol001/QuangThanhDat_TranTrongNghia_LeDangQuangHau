package model;

import java.util.HashMap;
import java.util.Map;

public class KhachHang {
    private String ten;
    private int tuoi;
    private String gioiTinh;
    private String maKH;
    private boolean laVong;
    private String maVong; // ✅ THÊM FIELD NÀY
    private Map<String, Integer> vatPhamYeuCau;
    private String avatarPath;

    // Constructor rỗng
    public KhachHang() {
        this.vatPhamYeuCau = new HashMap<>();
        this.maVong = "";
    }
    
    // Constructor đầy đủ
    public KhachHang(String ten, int tuoi, String gioiTinh, String maKH, boolean laVong) {
        this.ten = ten;
        this.tuoi = tuoi;
        this.gioiTinh = gioiTinh;
        this.maKH = maKH;
        this.laVong = laVong;
        this.maVong = "";
        this.vatPhamYeuCau = new HashMap<>();
    }

    // --- GETTERS & SETTERS ---
    public String getTen() { return ten; }
    public int getTuoi() { return tuoi; }
    public String getGioiTinh() { return gioiTinh; }
    public String getMaKH() { return maKH; }
    public boolean isLaVong() { return laVong; } 
    public String getMaVong() { return maVong; } // ✅ THÊM GETTER
    public Map<String, Integer> getVatPhamYeuCau() { return vatPhamYeuCau; }
    public String getAvatarPath() { return avatarPath; }

    public void setTen(String ten) { this.ten = ten; }
    public void setTuoi(int tuoi) { this.tuoi = tuoi; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }
    public void setMaKH(String maKH) { this.maKH = maKH; }
    public void setLaVong(boolean laVong) { this.laVong = laVong; }
    public void setMaVong(String maVong) { this.maVong = maVong; } // ✅ THÊM SETTER
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public void setVatPhamYeuCau(Map<String, Integer> vatPhamYeuCau) { 
        this.vatPhamYeuCau = vatPhamYeuCau; 
    }

    public void themVatPhamYeuCau(String tenVatPham, int soLuong) { 
        this.vatPhamYeuCau.put(tenVatPham, soLuong); 
    }

    @Override
    public String toString() {
        return "KhachHang{" +
                "ten='" + ten + '\'' +
                ", tuoi=" + tuoi +
                ", gioiTinh='" + gioiTinh + '\'' +
                ", maKH='" + maKH + '\'' +
                ", laVong=" + laVong +
                ", maVong='" + maVong + '\'' +
                ", avatarPath='" + avatarPath + '\'' +
                '}';
    }

    public String layThongTin() {
        return "Tên: " + ten
                + "\nTuổi: " + tuoi
                + "\nGiới tính: " + gioiTinh
                + "\nMã khách hàng: " + maKH
                + "\nLoại: " + (laVong ? "Vong (" + maVong + ")" : "Người thường");
    }
}