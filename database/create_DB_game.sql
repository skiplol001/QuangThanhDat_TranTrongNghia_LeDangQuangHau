CREATE DATABASE Game;
USE Game;
GO

-- Bảng 1: Vật phẩm trong game
CREATE TABLE Vat_Pham (
    Ma_SP INT IDENTITY(1,1),
    Ten_SP NVARCHAR(100),
    Gia_Ban INT,
    Gia_Mo_Khoa INT,
    CONSTRAINT PR_Vat_Pham PRIMARY KEY (Ma_SP)
);
GO

-- Bảng 2: Khách hàng gốc (từ file danh_khach_hang_that.txt)
CREATE TABLE Khach_Hang_Goc (
    Ma_KH VARCHAR(10),
    Ten_Khach_Hang NVARCHAR(100),
    Tuoi INT,
    Gioi_Tinh NVARCHAR(10),
    CONSTRAINT PR_Khach_Hang_Goc PRIMARY KEY (Ma_KH)
);
GO

-- Bảng 3: Khách hàng tạm thời (từ file danh_sach_khach_hang.txt)
CREATE TABLE Khach_Hang_Tam_Thoi (
    Ma_KH VARCHAR(10),
    Ten_Khach_Hang NVARCHAR(100),
    Tuoi INT,
    Gioi_Tinh NVARCHAR(10),
    Ma_Vong VARCHAR(10),
    La_Vong BIT,
    CONSTRAINT PR_Khach_Hang_Tam_Thoi PRIMARY KEY (Ma_KH)
);
GO

-- Bảng 4: Dữ liệu người chơi chính (single player)
CREATE TABLE Nguoi_Choi (
    ID_Nguoi_Choi INT,
    Ten_Nguoi_Choi NVARCHAR(100),
    Tien INT DEFAULT 0,
    Diem_Tinh_Than INT DEFAULT 0,
    So_Ngay_Choi INT DEFAULT 0,
    Ngay_Bat_Dau DATE DEFAULT GETDATE(),
    CONSTRAINT PR_Nguoi_Choi PRIMARY KEY (ID_Nguoi_Choi)
);
GO

-- Bảng 5: Kho đồ của người chơi (từ file inventory.txt)
CREATE TABLE Kho_Do (
    ID_KhoDo INT IDENTITY(1,1),
    ID_Nguoi_Choi INT NOT NULL,
    Ten_SP NVARCHAR(100),
    So_Luong INT DEFAULT 0,
    CONSTRAINT PR_Kho_Do PRIMARY KEY (ID_KhoDo),
    CONSTRAINT FK_Kho_Do_Nguoi_Choi FOREIGN KEY (ID_Nguoi_Choi) REFERENCES Nguoi_Choi(ID_Nguoi_Choi)
);
GO

-- Bảng 6: Vật phẩm đã mở khóa (từ file unlockvatpham.txt)
CREATE TABLE Vat_Pham_Mo_Khoa (
    ID_MoKhoa INT IDENTITY(1,1),
    ID_Nguoi_Choi INT NOT NULL,
    Ten_SP NVARCHAR(100),
    CONSTRAINT PR_Vat_Pham_Mo_Khoa PRIMARY KEY (ID_MoKhoa),
    CONSTRAINT FK_Vat_Pham_Mo_Khoa_Nguoi_Choi FOREIGN KEY (ID_Nguoi_Choi) REFERENCES Nguoi_Choi(ID_Nguoi_Choi)
);
GO

-- Bảng 7: Lịch sử ngày chơi
CREATE TABLE Lich_Su_Ngay_Choi (
    ID_LichSu INT IDENTITY(1,1),
    ID_Nguoi_Choi INT NOT NULL,
    Ngay_Choi DATE DEFAULT GETDATE(),
    So_Khach_Hang_Phuc_Vu INT DEFAULT 0,
    CONSTRAINT PR_Lich_Su_Ngay_Choi PRIMARY KEY (ID_LichSu),
    CONSTRAINT FK_Lich_Su_Ngay_Choi_Nguoi_Choi FOREIGN KEY (ID_Nguoi_Choi) REFERENCES Nguoi_Choi(ID_Nguoi_Choi)
);
GO