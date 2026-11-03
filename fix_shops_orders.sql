USE tmdd_db;

SET FOREIGN_KEY_CHECKS = 0;

-- 1. BẢNG SHOPS (3 Chuỗi Showroom)
INSERT INTO shops (id, name, description, address, contact_email, contact_phone, status, vendor_id) VALUES
(1, 'FurniHome Grand Showroom Cầu Giấy (Hà Nội)', 'Đại siêu thị Nội thất & Gia dụng 2.500m2 tại Hà Nội. Trưng bày hơn 500+ mẫu sofa, giường ngủ, bàn ăn mặt đá và thiết bị gia dụng Châu Âu.', '123 Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Hà Nội', 'caugiay@furnihome.vn', '0912.345.678', 'APPROVED', 2),
(2, 'FurniHome Premium Showroom Quận 1 (TP.HCM)', 'Showroom Flagship đẳng cấp tọa lạc tại trung tâm Sài Gòn. Chuyên phân phối các dòng sofa da bò Ý nhập khẩu và thiết bị bếp Bosch cao cấp.', '88 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', 'quan1@furnihome.vn', '0922.456.789', 'APPROVED', 3),
(3, 'FurniHome Mega Mall Đà Nẵng', 'Trung tâm trải nghiệm nội thất thông minh lớn nhất Miền Trung. Phục vụ toàn diện tư vấn thiết kế 3D và giao lắp ráp tận nơi.', '255 Nguyễn Văn Linh, Phường Vĩnh Trung, Quận Thanh Khê, Đà Nẵng', 'danang@furnihome.vn', '0934.567.890', 'APPROVED', 4)
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), address=VALUES(address), contact_phone=VALUES(contact_phone);

-- 2. BẢNG ORDERS
INSERT INTO orders (id, customer_id, recipient_name, recipient_phone, shipping_address, delivery_address_snapshot, note, total_amount, truck_shipping_fee, discount_amount, voucher_code, status, order_date) VALUES
(1, 6, 'Phạm Hải Đăng', '0918889999', '18 Phạm Hùng, Mỹ Đình, Nam Từ Liêm, Hà Nội', '18 Phạm Hùng, Tòa nhà Keangnam, Tầng 12, P. Mỹ Đình, Q. Nam Từ Liêm, Hà Nội', 'Giao bằng xe tải vào buổi sáng, có thang máy vận chuyển', 39500000, 0, 1000000, 'NOITHATTP', 'DELIVERED', '2026-10-25 09:30:00'),
(2, 7, 'Trần Thị Bích Ngọc', '0935123456', 'Khu biệt thự Thảo Điền, Quận 2, TP. Hồ Chí Minh', 'Biệt thự B12 Khu Thảo Điền, P. Thảo Điền, TP. Thủ Đức, TP.HCM', 'Cần kỹ thuật viên hỗ trợ lắp đặt tủ rượu và nối nguồn đèn LED', 38800000, 0, 500000, 'GIADUNGBOOK', 'SHIPPING', '2026-10-28 14:15:00'),
(3, 8, 'Lê Hoàng Nam', '0905987654', '120 Bạch Đằng, Quận Hải Châu, Đà Nẵng', '120 Bạch Đằng, P. Hải Châu 1, Q. Hải Châu, TP. Đà Nẵng', 'Gọi trước khi giao 30 phút để chuẩn bị phòng', 38900000, 0, 0, NULL, 'PROCESSING', '2026-11-01 10:00:00'),
(4, 6, 'Phạm Hải Đăng', '0918889999', '18 Phạm Hùng, Mỹ Đình, Nam Từ Liêm, Hà Nội', '18 Phạm Hùng, Mỹ Đình, Nam Từ Liêm, Hà Nội', 'Mua thêm máy pha cà phê cho phòng khách', 18000000, 0, 500000, 'GIADUNGBOOK', 'CONFIRMED', '2026-11-02 16:45:00'),
(5, 7, 'Trần Thị Bích Ngọc', '0935123456', 'Khu biệt thự Thảo Điền, Quận 2, TP. Hồ Chí Minh', 'Biệt thự B12 Thảo Điền, Q.2, TP.HCM', 'Đơn hàng mới tạo đang chờ tư vấn viên gọi điện', 16800000, 0, 0, NULL, 'PENDING', '2026-11-03 08:20:00')
ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), status=VALUES(status);

-- 3. BẢNG SITE_SETTINGS
INSERT INTO site_settings (id, site_name, hero_banner_text, contact_phone, contact_email, address, footer_text) VALUES
(1, 'FurniHome - Chuỗi Showroom Nội Thất & Thiết Bị Gia Dụng', 'Kiến tạo không gian sống hiện đại, đẳng cấp và tiện nghi cho mọi gia đình Việt', '1800 6868', 'hotro@furnihome.vn', 'Hệ thống Showroom FurniHome toàn quốc: Hà Nội - Đà Nẵng - TP. Hồ Chí Minh', '© 2026 FurniHome. Tất cả các quyền được bảo lưu. Chứng nhận chất lượng ISO 9001:2015.')
ON DUPLICATE KEY UPDATE contact_phone=VALUES(contact_phone), contact_email=VALUES(contact_email);

SET FOREIGN_KEY_CHECKS = 1;
