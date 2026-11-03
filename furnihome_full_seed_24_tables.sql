-- ============================================================
-- TOÀN BỘ DỮ LIỆU MẪU ĐẦY ĐỦ CHO TẤT CẢ 24 BẢNG CỦA CSDL TMDD_DB
-- ============================================================
USE tmdd_db;

SET FOREIGN_KEY_CHECKS = 0;

-- 1. BẢNG CATEGORIES (6 Danh mục ngành hàng)
INSERT INTO categories (id, name, description, image_url) VALUES
(1, 'Nội Thất Phòng Khách', 'Sofa da Ý cao cấp, bàn trà mặt đá phiến, kệ tivi gỗ sồi, ghế tập bành thư giãn', 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600'),
(2, 'Nội Thất Phòng Ngủ', 'Giường ngủ gỗ óc chó, tủ quần áo cánh kính trượt, đệm lò xo túi độc lập, bàn trang điểm', 'https://images.unsplash.com/photo-1616594039964-ae9021a400a0?w=600'),
(3, 'Bếp & Phòng Ăn', 'Bàn ăn mặt đá cẩm thạch Ceramic, ghế ăn bọc da cao cấp, tủ bếp Acrylic chống ẩm', 'https://images.unsplash.com/photo-1617806118233-18e1de247200?w=600'),
(4, 'Thiết Bị Gia Dụng Nhà Bếp', 'Nồi chiên không dầu dung tích lớn, bếp từ đôi Inverter, máy rửa bát tự động, lò vi sóng đối lưu', 'https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=600'),
(5, 'Gia Dụng Tiện Ích & Smarthome', 'Robot hút bụi lau nhà tự đổ rác, máy lọc không khí thông minh, máy hút ẩm dân dụng, bàn ủi hơi nước', 'https://images.unsplash.com/photo-1585659722983-3a675dabf23d?w=600'),
(6, 'Đèn & Trang Trí Decor', 'Đèn chùm pha lê nghệ thuật Bắc Âu, đèn cây góc sofa, gương soi đèn LED cảm ứng, thảm dệt tay', 'https://images.unsplash.com/photo-1513694203232-719a280e022f?w=600')
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), image_url=VALUES(image_url);

-- 2. BẢNG SHOPS (3 Chuỗi Showroom)
INSERT INTO shops (id, name, description, address, contact_email, contact_phone, status, owner_id) VALUES
(1, 'FurniHome Grand Showroom Cầu Giấy (Hà Nội)', 'Đại siêu thị Nội thất & Gia dụng 2.500m2 tại Hà Nội. Trưng bày hơn 500+ mẫu sofa, giường ngủ, bàn ăn mặt đá và thiết bị gia dụng Châu Âu.', '123 Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Hà Nội', 'caugiay@furnihome.vn', '0912.345.678', 'APPROVED', 2),
(2, 'FurniHome Premium Showroom Quận 1 (TP.HCM)', 'Showroom Flagship đẳng cấp tọa lạc tại trung tâm Sài Gòn. Chuyên phân phối các dòng sofa da bò Ý nhập khẩu và thiết bị bếp Bosch cao cấp.', '88 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', 'quan1@furnihome.vn', '0922.456.789', 'APPROVED', 3),
(3, 'FurniHome Mega Mall Đà Nẵng', 'Trung tâm trải nghiệm nội thất thông minh lớn nhất Miền Trung. Phục vụ toàn diện tư vấn thiết kế 3D và giao lắp ráp tận nơi.', '255 Nguyễn Văn Linh, Phường Vĩnh Trung, Quận Thanh Khê, Đà Nẵng', 'danang@furnihome.vn', '0934.567.890', 'APPROVED', 2)
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), address=VALUES(address), contact_phone=VALUES(contact_phone);

-- 3. BẢNG USERS (Tài khoản người dùng)
INSERT INTO users (id, username, password, full_name, email, phone, role, shipping_address, reward_points, enabled) VALUES
(1, 'admin', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Ban Giám Đốc Chuỗi FurniHome', 'admin@furnihome.vn', '18006868', 'ROLE_ADMIN', 'Tòa nhà FurniHome Tower, Cầu Giấy, Hà Nội', 9999, 1),
(2, 'vendor1', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Nguyễn Hoàng Anh - QL Showroom Hà Nội', 'hoanganh@furnihome.vn', '0912345678', 'ROLE_VENDOR', '123 Cầu Giấy, Hà Nội', 1000, 1),
(3, 'vendor2', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Trần Minh Tú - QL Showroom TP.HCM', 'minhtu@furnihome.vn', '0922456789', 'ROLE_VENDOR', '88 Nguyễn Huệ, Q.1, TP.HCM', 1000, 1),
(4, 'staff_hanoi', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Lê Thu Trang - NV Bán hàng & Duyệt đơn', 'thutrang@furnihome.vn', '0988111222', 'ROLE_SALES_STAFF', '123 Cầu Giấy, Hà Nội', 500, 1),
(5, 'tech_dung', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Vũ Quốc Dũng - Kỹ thuật viên Bảo hành', 'quocdung@furnihome.vn', '0977333444', 'ROLE_TECHNICIAN', 'Hà Nội & Lân cận', 500, 1),
(6, 'customer1', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Phạm Hải Đăng', 'haidang@gmail.com', '0918889999', 'ROLE_CUSTOMER', '18 Phạm Hùng, Phường Mỹ Đình, Nam Từ Liêm, Hà Nội', 500, 1),
(7, 'customer2', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Trần Thị Bích Ngọc', 'bichngoc@gmail.com', '0935123456', 'ROLE_CUSTOMER', 'Khu biệt thự Thảo Điền, Quận 2, TP. Hồ Chí Minh', 850, 1),
(8, 'customer3', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Lê Hoàng Nam', 'hoangnam@gmail.com', '0905987654', 'ROLE_CUSTOMER', '120 Bạch Đằng, Quận Hải Châu, Đà Nẵng', 320, 1),
(9, 'tech_hung', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Đặng Văn Hùng - KTV Trưởng Lắp đặt', 'hungktv@furnihome.vn', '0944555666', 'ROLE_TECHNICIAN', 'TP. Hồ Chí Minh', 600, 1),
(10, 'staff_hcm', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Phạm Mai Lan - Chuyên viên Tư vấn 3D', 'mailan@furnihome.vn', '0933777888', 'ROLE_SALES_STAFF', 'Quận 1, TP.HCM', 450, 1)
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), phone=VALUES(phone);

-- 4. BẢNG ADMINS
INSERT INTO admins (user_id, admin_level, department) VALUES
(1, 1, 'Hội đồng Quản trị FurniHome Việt Nam')
ON DUPLICATE KEY UPDATE department=VALUES(department);

-- 5. BẢNG SALES_STAFFS
INSERT INTO sales_staffs (user_id, staff_code, shop_id, position, commission_rate) VALUES
(4, 'NV-0004', 1, 'Chuyên viên Tư vấn Nội thất cao cấp', 3.00),
(10, 'NV-0010', 2, 'Chuyên viên Phối cảnh 3D & Duyệt đơn', 3.50)
ON DUPLICATE KEY UPDATE staff_code=VALUES(staff_code), position=VALUES(position);

-- 6. BẢNG TECHNICIANS
INSERT INTO technicians (user_id, technician_id, certification, active_area, rating) VALUES
(5, 'KTV-0005', 'Kỹ sư Cơ điện & Lắp ráp nội thất thông minh', 'Hà Nội & Lân cận', 4.95),
(9, 'KTV-0009', 'Chuyên gia Bảo hành Thiết bị Bếp Châu Âu', 'TP. Hồ Chí Minh & Miền Nam', 5.00)
ON DUPLICATE KEY UPDATE certification=VALUES(certification), active_area=VALUES(active_area);

-- 7. BẢNG CUSTOMERS
INSERT INTO customers (user_id, customer_code, shipping_address, reward_points, membership_tier) VALUES
(6, 'KH-00006', '18 Phạm Hùng, Phường Mỹ Đình, Nam Từ Liêm, Hà Nội', 500, 'GOLD'),
(7, 'KH-00007', 'Khu biệt thự Thảo Điền, Quận 2, TP. Hồ Chí Minh', 850, 'DIAMOND'),
(8, 'KH-00008', '120 Bạch Đằng, Quận Hải Châu, Đà Nẵng', 320, 'SILVER')
ON DUPLICATE KEY UPDATE customer_code=VALUES(customer_code), shipping_address=VALUES(shipping_address);

-- 8. BẢNG PRODUCTS (16 Sản phẩm chuẩn chỉnh)
INSERT INTO products (id, sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id) VALUES
(1, 'SOFA-GOC-L-01', 'Ghế Sofa Góc Chữ L Bọc Vải Bỉ Chống Thấm Cao Cấp', 'Sofa góc L kích thước lớn phù hợp phòng khách căn hộ sang trọng, chất vải Bỉ công nghệ kháng khuẩn chống bám bụi và chống thấm nước.', 40500000, 25, '2800 x 1700 x 850 mm', 'Khung gỗ sồi, vải nỉ Bỉ cao cấp', 36, 'https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?w=500', 'ACTIVE', 1, 3),
(2, 'TU-RUOU-PK-02', 'Tủ Rượu Phòng Khách Cánh Kính Cường Lực Sang Trọng', 'Tủ trưng bày rượu vang và phụ kiện phòng khách, cánh kính cường lực nhôm mạ đồng sang trọng, tích hợp đèn LED cảm biến thông minh.', 39300000, 18, '1200 x 400 x 2000 mm', 'Gỗ MDF chống ẩm An Cường, nhôm kính', 24, 'https://images.unsplash.com/photo-1594026112284-02bb6f3352fe?w=500', 'ACTIVE', 1, 2),
(3, 'GHE-THU-GIAN-03', 'Ghế Thư Giãn Đọc Sách Bọc Vải Nỉ Lông Cừu Cao Cấp', 'Ghế bập bênh đọc sách êm ái bọc nỉ lông cừu siêu mềm mịn, chân gỗ tự nhiên kết hợp khung thép carbon chịu lực 180kg.', 38100000, 30, '950 x 850 x 920 mm', 'Nỉ lông cừu, chân gỗ sồi tự nhiên', 24, 'https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=500', 'ACTIVE', 1, 1),
(4, 'KE-TIVI-GO-04', 'Kệ Tivi Gỗ Sồi Tự Nhiên Scandinavian 2m', 'Kệ tivi chế tác từ gỗ sồi Bắc Mỹ nhập khẩu, 4 ngăn kéo ray trượt giảm chấn êm ái, bề mặt sơn PU mờ 3 lớp chống ẩm mốc.', 38900000, 22, '2000 x 420 x 500 mm', 'Gỗ sồi tự nhiên Bắc Mỹ', 36, 'https://images.unsplash.com/photo-1595428774223-ef52624120d2?w=500', 'ACTIVE', 1, 3),
(5, 'BAN-TRA-DA-05', 'Bàn Trà Mặt Đá Phiến Ceramic Khung Kim Loại Mạ Titan', 'Bàn trà đôi tròn mặt đá phiến Ceramic chịu nhiệt chống trầy xước tuyệt đối, chân thép mạ vàng PVD phong cách Italia.', 6800000, 45, '800 x 800 x 450 mm', 'Mặt đá phiến Ceramic, chân PVD', 24, 'https://images.unsplash.com/photo-1533779283484-84e14c8cbcf0?w=500', 'ACTIVE', 1, 1),
(6, 'GIUONG-OC-CHO-06', 'Giường Ngủ Gỗ Óc Chó Bắc Mỹ Bọc Nệm Da Microfiber', 'Giường ngủ hiện đại gia công từ gỗ óc chó tự nhiên vân mây cao cấp, đầu giường bọc da Microfiber êm ái, thang giường thép hộp.', 28500000, 15, '1800 x 2000 mm', 'Gỗ óc chó tự nhiên, da Microfiber', 60, 'https://images.unsplash.com/photo-1616594039964-ae9021a400a0?w=500', 'ACTIVE', 2, 1),
(7, 'TU-AO-KINH-07', 'Tủ Quần Áo Cánh Kính Trượt Thông Minh 4 Cánh', 'Tủ áo thiết kế cao kịch trần, hệ cửa kính tràn viền chống bụi, khoang chứa tích hợp đèn LED thanh nhôm định hình hiện đại.', 24800000, 12, '2400 x 600 x 2600 mm', 'Khung nhôm xước mạ anode, kính khói', 36, 'https://images.unsplash.com/photo-1558997519-83ea9252def8?w=500', 'ACTIVE', 2, 2),
(8, 'BAN-AN-CAM-THACH-08', 'Bàn Ăn Mặt Đá Cẩm Thạch 6 Ghế Bọc Da Khung Inox', 'Bộ bàn ăn gia đình 6 người mặt đá Ceramic bóng chống ố vàng, chân bàn chữ X nghệ thuật, ghế ăn đệm mút D40 đàn hồi cao.', 18900000, 20, '1600 x 900 x 750 mm', 'Đá Ceramic nhân tạo, chân inox 304', 24, 'https://images.unsplash.com/photo-1617806118233-18e1de247200?w=500', 'ACTIVE', 3, 2),
(9, 'MAY-CA-PHE-09', 'Máy Pha Cà Phê Tự Động Inverter Đa Chức Năng', 'Máy pha cà phê Espresso tự xay hạt nguyên chất áp suất 15 bar, vòi đánh bọt sữa tự tạo bọt Cappuccino chuẩn Barista Ý.', 18500000, 35, '280 x 425 x 360 mm', 'Thép không gỉ cao cấp', 24, 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=500', 'ACTIVE', 4, 3),
(10, 'MAY-SUA-HAT-10', 'Máy Làm Sữa Hạt & Sinh Tố Đa Năng Thông Minh', 'Máy làm sữa hạt cối thủy tinh chịu nhiệt Borosilicate 1.75L, lưỡi dao 6 cánh siêu mịn không cần lọc qua rây, 10 chế độ nấu.', 12400000, 50, '220 x 220 x 450 mm', 'Cối thủy tinh Borosilicate', 24, 'https://images.unsplash.com/photo-1553530666-ba11a7da3888?w=500', 'ACTIVE', 4, 2),
(11, 'LO-VI-SONG-11', 'Lò Vi Sóng Đối Lưu Tích Hợp Nướng Điện Tử', 'Lò vi sóng dung tích lớn 32L công nghệ biến tần Inverter gia nhiệt tuần hoàn 3D, màn hình cảm ứng điện tử LED sang trọng.', 15600000, 28, '520 x 410 x 310 mm', 'Thép sơn tĩnh điện chống dính', 36, 'https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=500', 'ACTIVE', 4, 1),
(12, 'ROBOT-HUT-BUI-12', 'Robot Hút Bụi Lau Nhà Lidar Tự Động Giặt Giẻ', 'Robot hút bụi lực hút 7000Pa dẫn đầu, công nghệ định vị Lidar 3D tránh chướng ngại vật, trạm sạc tự đổ rác và sấy khô giẻ khí nóng.', 16800000, 40, '350 x 350 x 98 mm', 'Vỏ ABS bóng chống trầy xước', 24, 'https://images.unsplash.com/photo-1518770660439-4636190af475?w=500', 'ACTIVE', 5, 3),
(13, 'NOI-CHIEN-13', 'Nồi Chiên Không Dầu Điện Tử XXL Công Nghệ Rapid Air', 'Nồi chiên dung tích 7.2L chiên gà nguyên con không cần lật, công nghệ luân chuyển khí nóng giảm 90% lượng dầu mỡ thừa.', 4200000, 60, '380 x 380 x 400 mm', 'Nhựa PP cao cấp, lòng nồi chống dính', 24, 'https://images.unsplash.com/photo-1585515320310-259814833e62?w=600', 'ACTIVE', 4, 1),
(14, 'MAY-LOC-KK-14', 'Máy Lọc Không Khí Khử Khuẩn HEPA H13 Thông Minh', 'Máy lọc màng lọc HEPA tiêu chuẩn loại bỏ 99.97% bụi mịn PM2.5 và vi khuẩn, cảm biến chất lượng không khí báo đèn LED 4 màu.', 9800000, 32, '300 x 300 x 650 mm', 'Nhựa ABS kháng khuẩn', 24, 'https://images.unsplash.com/photo-1585659722983-3a675dabf23d?w=600', 'ACTIVE', 5, 2),
(15, 'DEN-CHUM-15', 'Đèn Chùm Pha Lê Nghệ Thuật Bắc Âu Decor Phòng Khách', 'Đèn chùm trang trí trần phòng khách pha lê K9 tán sắc cầu vồng, thân hợp kim mạ vàng 24K sang trọng, 3 chế độ ánh sáng.', 8600000, 20, 'Đường kính 800mm, cao 600mm', 'Pha lê K9, hợp kim mạ vàng', 24, 'https://images.unsplash.com/photo-1513694203232-719a280e022f?w=600', 'ACTIVE', 6, 1),
(16, 'THAM-SOFA-16', 'Thảm Trải Sàn Sofa Dệt Tay Họa Tiết Trừu Tượng 2mx3m', 'Thảm sofa nỉ ngắn dệt mật độ sợi cao êm ái chống trơn trượt, hoa văn phong cách nghệ thuật đương đại phù hợp căn hộ hiện đại.', 3800000, 40, '2000 x 3000 mm', 'Sợi Polypropylene dệt nhiệt', 12, 'https://images.unsplash.com/photo-1600121848594-d8644e57abab?w=600', 'ACTIVE', 6, 1)
ON DUPLICATE KEY UPDATE name=VALUES(name), price=VALUES(price), stock_quantity=VALUES(stock_quantity), image_url=VALUES(image_url);

-- 9. BẢNG VOUCHERS (Mã giảm giá)
INSERT INTO vouchers (id, voucher_code, title, discount_value, min_order_amount, valid_until, is_active) VALUES
(1, 'NOITHATTP', 'Giảm 1Tr cho đơn hàng nội thất từ 10Tr', 1000000, 10000000, '2026-12-31', 1),
(2, 'GIADUNGBOOK', 'Giảm 500K cho thiết bị gia dụng bếp từ 3Tr', 500000, 3000000, '2026-12-31', 1),
(3, 'FREESHIPHOME', 'Miễn phí hoàn toàn vận chuyển xe tải & lắp đặt', 350000, 5000000, '2026-12-31', 1),
(4, 'FURNI2026', 'Ưu đãi chào đón năm mới 2026 giảm 10%', 1500000, 15000000, '2026-12-31', 1)
ON DUPLICATE KEY UPDATE title=VALUES(title), discount_value=VALUES(discount_value);

-- 10. BẢNG CARTS & CART_ITEMS
INSERT INTO carts (id, customer_id, subtotal) VALUES
(1, 6, 40500000),
(2, 7, 39300000),
(3, 8, 16800000)
ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal);

INSERT INTO cart_items (id, cart_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 1, 40500000),
(2, 2, 2, 1, 39300000),
(3, 3, 12, 1, 16800000)
ON DUPLICATE KEY UPDATE quantity=VALUES(quantity), unit_price=VALUES(unit_price);

-- 11. BẢNG ORDERS (5 Đơn hàng đa dạng trạng thái)
INSERT INTO orders (id, customer_id, recipient_name, recipient_phone, shipping_address, delivery_address_snapshot, note, total_amount, truck_shipping_fee, discount_amount, voucher_code, status, order_date) VALUES
(1, 6, 'Phạm Hải Đăng', '0918889999', '18 Phạm Hùng, Mỹ Đình, Nam Từ Liêm, Hà Nội', '18 Phạm Hùng, Tòa nhà Keangnam, Tầng 12, P. Mỹ Đình, Q. Nam Từ Liêm, Hà Nội', 'Giao bằng xe tải vào buổi sáng, có thang máy vận chuyển', 39500000, 0, 1000000, 'NOITHATTP', 'DELIVERED', '2026-10-25 09:30:00'),
(2, 7, 'Trần Thị Bích Ngọc', '0935123456', 'Khu biệt thự Thảo Điền, Quận 2, TP. Hồ Chí Minh', 'Biệt thự B12 Khu Thảo Điền, P. Thảo Điền, TP. Thủ Đức, TP.HCM', 'Cần kỹ thuật viên hỗ trợ lắp đặt tủ rượu và nối nguồn đèn LED', 38800000, 0, 500000, 'GIADUNGBOOK', 'SHIPPING', '2026-10-28 14:15:00'),
(3, 8, 'Lê Hoàng Nam', '0905987654', '120 Bạch Đằng, Quận Hải Châu, Đà Nẵng', '120 Bạch Đằng, P. Hải Châu 1, Q. Hải Châu, TP. Đà Nẵng', 'Gọi trước khi giao 30 phút để chuẩn bị phòng', 38900000, 0, 0, NULL, 'PROCESSING', '2026-11-01 10:00:00'),
(4, 6, 'Phạm Hải Đăng', '0918889999', '18 Phạm Hùng, Mỹ Đình, Nam Từ Liêm, Hà Nội', '18 Phạm Hùng, Mỹ Đình, Nam Từ Liêm, Hà Nội', 'Mua thêm máy pha cà phê cho phòng khách', 18000000, 0, 500000, 'GIADUNGBOOK', 'CONFIRMED', '2026-11-02 16:45:00'),
(5, 7, 'Trần Thị Bích Ngọc', '0935123456', 'Khu biệt thự Thảo Điền, Quận 2, TP. Hồ Chí Minh', 'Biệt thự B12 Thảo Điền, Q.2, TP.HCM', 'Đơn hàng mới tạo đang chờ tư vấn viên gọi điện', 16800000, 0, 0, NULL, 'PENDING', '2026-11-03 08:20:00')
ON DUPLICATE KEY UPDATE total_amount=VALUES(total_amount), status=VALUES(status);

-- 12. BẢNG ORDER_ITEMS
INSERT INTO order_items (id, order_id, product_id, shop_id, quantity, price, subtotal, status) VALUES
(1, 1, 1, 3, 1, 40500000, 40500000, 'DELIVERED'),
(2, 2, 2, 2, 1, 39300000, 39300000, 'SHIPPING'),
(3, 3, 4, 3, 1, 38900000, 38900000, 'PROCESSING'),
(4, 4, 9, 3, 1, 18500000, 18500000, 'CONFIRMED'),
(5, 5, 12, 3, 1, 16800000, 16800000, 'PENDING')
ON DUPLICATE KEY UPDATE subtotal=VALUES(subtotal), status=VALUES(status);

-- 13. BẢNG PAYMENTS
INSERT INTO payments (id, payment_code, order_id, amount, payment_method, status, transaction_ref, collector_name, payment_time) VALUES
(1, 'PAY-2026-001', 1, 39500000, 'COD', 'PAID', 'COD-CASH-001', 'Đội xe tải FurniHome Logistics', '2026-10-25 11:30:00'),
(2, 'PAY-2026-002', 2, 38800000, 'VIETQR', 'PAID', 'MBB-VQR-889922', NULL, '2026-10-28 14:20:00'),
(3, 'PAY-2026-003', 3, 38900000, 'VIETQR', 'PAID', 'VCB-VQR-772211', NULL, '2026-11-01 10:10:00'),
(4, 'PAY-2026-004', 4, 18000000, 'COD', 'PENDING', NULL, 'Đội giao hàng Cầu Giấy', NULL),
(5, 'PAY-2026-005', 5, 16800000, 'VIETQR', 'PENDING', NULL, NULL, NULL)
ON DUPLICATE KEY UPDATE amount=VALUES(amount), status=VALUES(status);

-- 14. BẢNG COD_PAYMENTS
INSERT INTO cod_payments (payment_id, collector_name, cash_collected, confirmed_at) VALUES
(1, 'Đội xe tải FurniHome Logistics - Tài xế Nguyễn Văn Chung', 39500000, '2026-10-25 11:35:00'),
(4, 'Đội giao hàng Showroom Cầu Giấy', 0, NULL)
ON DUPLICATE KEY UPDATE collector_name=VALUES(collector_name);

-- 15. BẢNG VIETQR_PAYMENTS
INSERT INTO vietqr_payments (payment_id, beneficiary_bank, account_number, qr_payload, transaction_reference) VALUES
(2, 'MBBank Quân Đội', '0922456789', '00020101021238580010A00000072701280006970422011409224567895204601153037045408', 'MBB-VQR-889922'),
(3, 'Vietcombank', '0934567890', '00020101021238580010A00000072701280006970422011409345678905204601153037045408', 'VCB-VQR-772211')
ON DUPLICATE KEY UPDATE beneficiary_bank=VALUES(beneficiary_bank);

-- 16. BẢNG WAREHOUSE_EXPORTS (Lệnh xuất kho xe tải)
INSERT INTO warehouse_exports (id, export_code, order_id, shop_id, shipping_provider, tracking_code, status, export_date) VALUES
(1, 'XK-2026-001', 1, 1, 'FurniHome Logistics Chuyên Dụng', 'TRUCK-HN-001', 'COMPLETED', '2026-10-25 10:00:00'),
(2, 'XK-2026-002', 2, 2, 'FurniHome Logistics Chuyên Dụng', 'TRUCK-HCM-002', 'SHIPPING', '2026-10-28 15:00:00')
ON DUPLICATE KEY UPDATE status=VALUES(status);

-- 17. BẢNG DELIVERY_NOTES (Phiếu giao hàng & biên bản bàn giao xe tải)
INSERT INTO delivery_notes (id, delivery_note_code, warehouse_export_id, estimated_delivery_date, driver_name, truck_license_plate, delivery_notes, status) VALUES
(1, 'PGH-2026-001', 1, '2026-10-25', 'Nguyễn Văn Chung', '29H-888.66 (Xe tải 2.5 Tấn có bửng nâng)', 'Đã khiêng sofa lên phòng khách tầng 12, khách hàng đã kiểm tra vải nỉ nguyên vẹn và ký nhận nghiệm thu.', 'DELIVERED'),
(2, 'PGH-2026-002', 2, '2026-10-29', 'Trần Văn Quyết', '51D-999.88 (Xe tải chuyên dụng nội thất)', 'Xe đang di chuyển đến khu biệt thự Thảo Điền Quận 2, kèm 2 kỹ thuật viên hỗ trợ lắp ráp.', 'IN_TRANSIT')
ON DUPLICATE KEY UPDATE driver_name=VALUES(driver_name), status=VALUES(status);

-- 18. BẢNG WARRANTY_CARDS (Thẻ bảo hành điện tử theo Serial)
INSERT INTO warranty_cards (id, warranty_card_code, serial_number, product_id, order_item_id, customer_id, start_date, end_date, status) VALUES
(1, 'TBH-2026-001', 'SN-SOFA-BLG-202601', 1, 1, 6, '2026-10-25', '2029-10-25', 'ACTIVE'),
(2, 'TBH-2026-002', 'SN-TU-RUOU-LED-202602', 2, 2, 7, '2026-10-28', '2028-10-28', 'ACTIVE'),
(3, 'TBH-2026-003', 'SN-ROBOT-LIDAR-202603', 12, 5, 7, '2026-11-01', '2028-11-01', 'ACTIVE')
ON DUPLICATE KEY UPDATE serial_number=VALUES(serial_number), status=VALUES(status);

-- 19. BẢNG REPAIR_TICKETS (Phiếu sửa chữa bảo hành)
INSERT INTO repair_tickets (id, ticket_code, warranty_card_id, technician_id, issue_description, warranty_type, repair_cost, status, receive_date, completed_date) VALUES
(1, 'PSC-2026-001', 1, 5, 'Khách báo một chốt chân gỗ sofa bị kênh nhẹ khi đặt trên sàn gạch men.', 'FREE', 0, 'COMPLETED', '2026-10-26 08:30:00', '2026-10-26 10:00:00'),
(2, 'PSC-2026-002', 2, 9, 'Hỗ trợ kiểm tra đấu nối nguồn điện cho hệ thống đèn LED cánh kính tủ rượu.', 'FREE', 0, 'ASSIGNED', '2026-11-02 09:00:00', NULL)
ON DUPLICATE KEY UPDATE issue_description=VALUES(issue_description);

-- 20. BẢNG REVIEWS (Đánh giá nhận xét)
INSERT INTO reviews (id, rating, comment, product_id, user_id, created_at) VALUES
(1, 5, 'Bộ sofa góc chữ L màu xanh ngọc vải Bỉ ở ngoài đẹp hơn trong ảnh rất nhiều! Đệm ngồi êm ái đàn hồi tốt, hai bạn kỹ thuật viên chở xe tải khiêng lên tầng 12 lắp ráp cực kỳ cẩn thận và nhiệt tình.', 1, 6, '2026-10-25 15:00:00'),
(2, 5, 'Tủ rượu cánh kính đèn LED cảm ứng sang xịn mịn, khách đến chơi nhà ai cũng khen. Đóng gói gỗ pallet bọc màng xốp rất kỹ lưỡng.', 2, 7, '2026-10-29 18:30:00'),
(3, 5, 'Máy pha cà phê pha Espresso thơm béo ngậy chuẩn vị Ý, vòi đánh bọt sữa Cappuccino siêu mịn. Xứng đáng 5 sao cho chuỗi FurniHome!', 9, 6, '2026-11-02 20:00:00')
ON DUPLICATE KEY UPDATE comment=VALUES(comment);

-- 21. BẢNG ORDER_STATUSES
INSERT IGNORE INTO order_statuses (status_code, status_name, description) VALUES
('PENDING', 'Chờ xử lý', 'Đơn hàng mới tạo, đang chờ nhân viên bán hàng gọi xác nhận'),
('CONFIRMED', 'Đã xác nhận', 'Nhân viên đã xác nhận thông tin đơn hàng và địa chỉ giao'),
('PROCESSING', 'Đang đóng gói', 'Đơn hàng đang được kho xuất và đóng gói xe tải'),
('SHIPPING', 'Đang vận chuyển', 'Đội xe tải chuyên dụng đang giao và hỗ trợ lắp đặt tại nhà'),
('DELIVERED', 'Đã bàn giao', 'Khách hàng đã ký biên bản bàn giao và nghiệm thu xong'),
('CANCELLED', 'Đã hủy', 'Đơn hàng đã bị hủy theo yêu cầu');

-- 22. BẢNG PAYMENT_STATUSES
INSERT IGNORE INTO payment_statuses (status_code, status_name, description) VALUES
('UNPAID', 'Chưa thanh toán', 'Giao dịch chưa thanh toán tiền'),
('PENDING', 'Đang chờ xử lý', 'Giao dịch chuyển khoản đang chờ ngân hàng xác nhận webhook'),
('PAID', 'Đã thanh toán', 'Giao dịch đã nhận đủ tiền thành công'),
('REFUNDED', 'Đã hoàn tiền', 'Giao dịch đã được hoàn trả lại cho khách'),
('FAILED', 'Thất bại', 'Thanh toán không thành công do hủy hoặc lỗi mạng');

-- 23. BẢNG SITE_SETTINGS
INSERT INTO site_settings (id, site_name, site_slogan, contact_phone, contact_email, address, footer_text) VALUES
(1, 'FurniHome - Chuỗi Showroom Nội Thất & Thiết Bị Gia Dụng', 'Kiến tạo không gian sống hiện đại, đẳng cấp và tiện nghi cho mọi gia đình Việt', '1800 6868', 'hotro@furnihome.vn', 'Hệ thống Showroom FurniHome toàn quốc: Hà Nội - Đà Nẵng - TP. Hồ Chí Minh', '© 2026 FurniHome. Tất cả các quyền được bảo lưu. Chứng nhận chất lượng ISO 9001:2015.')
ON DUPLICATE KEY UPDATE contact_phone=VALUES(contact_phone), contact_email=VALUES(contact_email);

SET FOREIGN_KEY_CHECKS = 1;
