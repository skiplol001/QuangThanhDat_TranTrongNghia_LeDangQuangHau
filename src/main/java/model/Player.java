package model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Player {
    private String playerId;
    private int money;
    private int mentalPoints;
    private int currentDay; 
    private Map<String, Integer> inventory;
    private Set<String> unlockedItems;

    public Player(String playerId) {
        this.playerId = playerId;
        this.inventory = new HashMap<>();
        this.unlockedItems = new HashSet<>();
        loadFromDatabase();
    }

    private void loadFromDatabase() {
        PlayerData data = DatabaseStorage.loadPlayerData(playerId);
        this.money = data.getTien();
        this.mentalPoints = data.getDiemTinhThan();
        this.currentDay = data.getSoNgayChoi(); 
        this.inventory = data.getInventory() != null ? data.getInventory() : new HashMap<>();
        this.unlockedItems = data.getUnlockedItems() != null ? data.getUnlockedItems() : new HashSet<>(); 
    }

    public String getPlayerId() { return playerId; } 
    public String getTenNguoiChoi() { 
        PlayerData data = DatabaseStorage.loadPlayerData(playerId);
        return data.getTenNguoiChoi();
    } 
    public int getMoney() { return money; }
    public void setMoney(int money) {
        this.money = money;
        saveToDatabase();
    }

    public int getMentalPoints() { return mentalPoints; }
    public void setMentalPoints(int mentalPoints) {
        this.mentalPoints = mentalPoints;
        saveToDatabase();
    }
    
    public int getCurrentDay() { return currentDay; } 
    public void setCurrentDay(int currentDay) {
        this.currentDay = currentDay;
        saveToDatabase();
    }

    public int getDiemTinhThan() { return mentalPoints; } 
    public int getTien() { return money; } 

    // Quản lý Kho đồ
    public Map<String, Integer> getInventory() {
        return new HashMap<>(inventory);
    }

    public void addItem(String itemName, int quantity) {
        inventory.put(itemName, inventory.getOrDefault(itemName, 0) + quantity);
        saveToDatabase();
    }
    
    public void removeItem(String itemName, int quantity) {
        int current = inventory.getOrDefault(itemName, 0);
        if (current <= quantity) {
            inventory.remove(itemName);
        } else {
            inventory.put(itemName, current - quantity);
        }
        saveToDatabase();
    }

    // Quản lý Vật phẩm đã mở khóa
    public Set<String> getUnlockedItems() {
        return new HashSet<>(unlockedItems);
    }
    
    public void unlockItem(String itemName) {
        this.unlockedItems.add(itemName);
        saveToDatabase();
    }
    
    public boolean isItemUnlocked(String itemName) {
        return this.unlockedItems.contains(itemName);
    }

    // Lưu dữ liệu vào CSDL
    public void saveToDatabase() {
        PlayerData data = toPlayerData();
        DatabaseStorage.savePlayerData(playerId, data);
    }
    
    public PlayerData toPlayerData() {
        PlayerData data = new PlayerData();
        data.setIdNguoiChoi(Integer.parseInt(playerId));
        data.setTenNguoiChoi(getTenNguoiChoi());
        data.setTien(this.money);
        data.setDiemTinhThan(this.mentalPoints);
        data.setSoNgayChoi(this.currentDay);
        data.setInventory(this.inventory);
        data.setUnlockedItems(this.unlockedItems);
        return data;
    }
}