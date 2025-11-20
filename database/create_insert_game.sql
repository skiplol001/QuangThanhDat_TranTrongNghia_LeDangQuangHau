-- 1. Dữ liệu cho Vat_Pham (vatpham.txt)
INSERT INTO Vat_Pham (Ten_SP, Gia_Ban, Gia_Mo_Khoa) VALUES
(N'Bánh mì', 50, 0),
(N'Nước suối', 30, 0),
(N'Thuốc', 100, 500),
(N'Snack', 20, 300),
(N'Cà phê', 80, 400),
(N'Bánh ngọt', 60, 350);
GO

-- 2. Dữ liệu cho Nguoi_Choi (player_data.txt và count.txt)
INSERT INTO Nguoi_Choi (ID_Nguoi_Choi, Ten_Nguoi_Choi, Tien, Diem_Tinh_Than, So_Ngay_Choi) VALUES
(1, N'Player1', 10000, 100, 4);
GO

-- 3. Dữ liệu cho Khach_Hang_Goc (danh_khach_hang_that.txt)
INSERT INTO Khach_Hang_Goc (Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh) VALUES
('KH001', N'Tiểu Lạc', 18, N'Nữ'),
('KH002', N'Shyn Mụi Mụi', 20, N'Nữ'),
('KH003', N'Huyền Thanh Tố Uyển', 19, N'Nữ'),
('KH004', N'Lam Thanh Minh Trọng', 18, N'Nam'),
('KH005', N'Nguyễn Tấn Thành', 18, N'Nam'),
('KH006', N'Furina de fontaine', 21, N'Nữ'),
('KH007', N'Focalors de fontaine', 26, N'Nữ'),
('KH008', N'Silas de rogue', 27, N'Nam'),
('KH009', N'Liễu Như Yên', 27, N'Nữ'),
('KH010', N'Thầy Bạch', 18, N'Nam');
GO

-- 4. Dữ liệu cho Khach_Hang_Tam_Thoi (danh_sach_khach_hang.txt)
INSERT INTO Khach_Hang_Tam_Thoi (Ma_KH, Ten_Khach_Hang, Tuoi, Gioi_Tinh, Ma_Vong, La_Vong) VALUES
('V4844', N'Liễu Như Yên', 129, N'Nữ', 'V4844', 1),
('KH003', N'Tiểu Lạc', 18, N'Nữ', NULL, 0),
('V3409', N'Shyn Mụi Mụi', 173, N'Nữ', 'V3409', 1),
('KH005', N'Tăng Quốc Cường', 28, N'Nam', NULL, 0),
('V3085', N'Thầy Bạch', 150, N'Nam', 'V3085', 1),
('V5504', N'Nguyệt Lam Tiểu Thư', 189, N'Nữ', 'V5504', 1),
('KH10', N'Huyền Thanh Tố Uyển', 19, N'Nữ', NULL, 0),
('V9039', N'Lữ Khách Phương Bắc', 128, N'Nữ', 'V9039', 1),
('KH012', N'Lữ Khách Phương Bắc', 18, N'Nam', NULL, 0),
('KH013', N'Silas de rogue', 18, N'Nam', NULL, 0);
GO

-- 5. Dữ liệu cho Kho_Do (inventory.txt)
INSERT INTO Kho_Do (ID_Nguoi_Choi, Ten_SP, So_Luong) VALUES
(1, N'Bánh mì', 1);
GO

-- 6. Dữ liệu cho Vat_Pham_Mo_Khoa (unlockvatpham.txt)
INSERT INTO Vat_Pham_Mo_Khoa (ID_Nguoi_Choi, Ten_SP) VALUES
(1, N'Bánh mì'),
(1, N'Nước suối'),
(1, N'Thuốc');
GO