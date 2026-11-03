-- ============================================================
-- FURNIHOME - CHUỖI SHOWROOM NỘI THẤT & THIẾT BỊ GIA DỤNG
-- Database Script SQL chuẩn hóa 100% đồng bộ Sơ đồ lớp & Đặc tả Use Case
-- ============================================================

CREATE DATABASE IF NOT EXISTS `tmdd_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `tmdd_db`;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `repair_tickets`;
DROP TABLE IF EXISTS `warranty_cards`;
DROP TABLE IF EXISTS `delivery_notes`;
DROP TABLE IF EXISTS `warehouse_exports`;
DROP TABLE IF EXISTS `payments`;
DROP TABLE IF EXISTS `reviews`;
DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `orders`;
DROP TABLE IF EXISTS `products`;
DROP TABLE IF EXISTS `shops`;
DROP TABLE IF EXISTS `categories`;
DROP TABLE IF EXISTS `vouchers`;
DROP TABLE IF EXISTS `site_settings`;
DROP TABLE IF EXISTS `users`;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. Bảng NGUỜI DÙNG (users)
CREATE TABLE `users` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `full_name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(100) NOT NULL UNIQUE,
  `phone` VARCHAR(20) DEFAULT NULL,
  `role` VARCHAR(30) NOT NULL,
  `shipping_address` VARCHAR(255) DEFAULT NULL,
  `reward_points` INT DEFAULT 0,
  `enabled` BIT(1) NOT NULL DEFAULT b'1',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng CỬA HÀNG / SHOWROOM (shops)
CREATE TABLE `shops` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `description` TEXT DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `contact_email` VARCHAR(100) DEFAULT NULL,
  `contact_phone` VARCHAR(20) DEFAULT NULL,
  `logo_url` VARCHAR(255) DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
  `vendor_id` BIGINT NOT NULL UNIQUE,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_shops_vendor` FOREIGN KEY (`vendor_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng DANH MỤC NỘI THẤT & GIA DỤNG (categories)
CREATE TABLE `categories` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL UNIQUE,
  `description` TEXT DEFAULT NULL,
  `image_url` VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng SẢN PHẨM (products)
CREATE TABLE `products` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `sku` VARCHAR(50) DEFAULT NULL,
  `name` VARCHAR(150) NOT NULL,
  `description` TEXT DEFAULT NULL,
  `price` DECIMAL(12,2) NOT NULL,
  `stock_quantity` INT NOT NULL DEFAULT 0,
  `dimensions` VARCHAR(100) DEFAULT NULL,
  `material` VARCHAR(100) DEFAULT NULL,
  `warranty_months` INT DEFAULT 12,
  `image_url` VARCHAR(500) DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  `category_id` BIGINT NOT NULL,
  `shop_id` BIGINT NOT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`),
  CONSTRAINT `fk_products_shop` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Bảng ĐƠN HÀNG (orders)
CREATE TABLE `orders` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `customer_id` BIGINT NOT NULL,
  `recipient_name` VARCHAR(100) NOT NULL,
  `recipient_phone` VARCHAR(20) NOT NULL,
  `shipping_address` VARCHAR(255) NOT NULL,
  `delivery_address_snapshot` VARCHAR(255) DEFAULT NULL,
  `note` TEXT DEFAULT NULL,
  `total_amount` DECIMAL(12,2) NOT NULL,
  `truck_shipping_fee` DECIMAL(12,2) DEFAULT 0.00,
  `discount_amount` DECIMAL(12,2) DEFAULT 0.00,
  `voucher_code` VARCHAR(50) DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  `order_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_orders_customer` FOREIGN KEY (`customer_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Bảng CHI TIẾT ĐƠN HÀNG (order_items)
CREATE TABLE `order_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL,
  `product_id` BIGINT NOT NULL,
  `shop_id` BIGINT NOT NULL,
  `quantity` INT NOT NULL,
  `price` DECIMAL(12,2) NOT NULL,
  `subtotal` DECIMAL(12,2) NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `fk_items_shop` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Bảng THANH TOÁN (payments)
CREATE TABLE `payments` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `payment_code` VARCHAR(50) NOT NULL UNIQUE,
  `order_id` BIGINT NOT NULL,
  `amount` DECIMAL(12,2) NOT NULL,
  `payment_method` VARCHAR(20) NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  `transaction_ref` VARCHAR(100) DEFAULT NULL,
  `collector_name` VARCHAR(100) DEFAULT NULL,
  `payment_time` DATETIME DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_payments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. Bảng LỆNH XUẤT KHO XE TẢI (warehouse_exports)
CREATE TABLE `warehouse_exports` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `export_code` VARCHAR(50) NOT NULL UNIQUE,
  `order_id` BIGINT NOT NULL UNIQUE,
  `shop_id` BIGINT NOT NULL,
  `shipping_provider` VARCHAR(100) NOT NULL,
  `tracking_code` VARCHAR(50) DEFAULT NULL,
  `status` VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  `export_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_exports_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_exports_shop` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Bảng PHIẾU GIAO HÀNG XE TẢI (delivery_notes)
CREATE TABLE `delivery_notes` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `delivery_note_code` VARCHAR(50) NOT NULL UNIQUE,
  `warehouse_export_id` BIGINT NOT NULL UNIQUE,
  `estimated_delivery_date` DATE DEFAULT NULL,
  `driver_name` VARCHAR(100) NOT NULL,
  `truck_license_plate` VARCHAR(30) NOT NULL,
  `delivery_notes` TEXT DEFAULT NULL,
  `status` VARCHAR(30) NOT NULL DEFAULT 'SCHEDULED',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_delivery_export` FOREIGN KEY (`warehouse_export_id`) REFERENCES `warehouse_exports` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. Bảng THẺ BẢO HÀNH ĐIỆN TỬ (warranty_cards)
CREATE TABLE `warranty_cards` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `warranty_card_code` VARCHAR(50) NOT NULL UNIQUE,
  `serial_number` VARCHAR(100) NOT NULL UNIQUE,
  `product_id` BIGINT NOT NULL,
  `order_item_id` BIGINT DEFAULT NULL,
  `customer_id` BIGINT NOT NULL,
  `start_date` DATE NOT NULL,
  `end_date` DATE NOT NULL,
  `status` VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_warranty_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `fk_warranty_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_warranty_customer` FOREIGN KEY (`customer_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. Bảng PHIẾU TIẾP NHẬN & SỬA CHỮA BẢO HÀNH (repair_tickets)
CREATE TABLE `repair_tickets` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `ticket_code` VARCHAR(50) NOT NULL UNIQUE,
  `warranty_card_id` BIGINT NOT NULL,
  `technician_id` BIGINT DEFAULT NULL,
  `issue_description` TEXT NOT NULL,
  `warranty_type` VARCHAR(50) NOT NULL DEFAULT 'FREE',
  `repair_cost` DECIMAL(12,2) DEFAULT 0.00,
  `status` VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
  `receive_date` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `completed_date` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_tickets_warranty` FOREIGN KEY (`warranty_card_id`) REFERENCES `warranty_cards` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_tickets_technician` FOREIGN KEY (`technician_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. Bảng ĐÁNH GIÁ (reviews)
CREATE TABLE `reviews` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `rating` INT NOT NULL,
  `comment` TEXT DEFAULT NULL,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `product_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  CONSTRAINT `fk_reviews_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reviews_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 13. Bảng MÃ GIẢM GIÁ (vouchers)
CREATE TABLE `vouchers` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `code` VARCHAR(50) NOT NULL UNIQUE,
  `name` VARCHAR(150) NOT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  `discount_type` VARCHAR(20) NOT NULL,
  `discount_value` DECIMAL(12,2) NOT NULL,
  `min_order_amount` DECIMAL(12,2) DEFAULT 0,
  `max_discount_amount` DECIMAL(12,2) DEFAULT NULL,
  `active` BIT(1) NOT NULL DEFAULT b'1',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 14. Bảng CẤU HÌNH HỆ THỐNG (site_settings)
CREATE TABLE `site_settings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `site_name` VARCHAR(150) NOT NULL,
  `logo_url` VARCHAR(500) DEFAULT NULL,
  `contact_email` VARCHAR(100) DEFAULT NULL,
  `contact_phone` VARCHAR(20) DEFAULT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `hero_banner_text` VARCHAR(500) DEFAULT NULL,
  `footer_text` VARCHAR(255) DEFAULT NULL,
  `maintenance_mode` BIT(1) NOT NULL DEFAULT b'0',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- DỮ LIỆU KHỞI TẠO ĐỒNG BỘ CÁC ACTORS & NGHIỆP VỤ
-- ============================================================

-- Users: Mật khẩu chuẩn 123 (BCrypt hash)
INSERT INTO `users` (`id`, `username`, `password`, `full_name`, `email`, `phone`, `role`, `shipping_address`, `reward_points`, `enabled`, `created_at`) VALUES
(1, 'admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym5p.D3xX9H29x66y24z0S', 'Ban Giám Đốc Chuỗi FurniHome', 'admin@furnihome.vn', '18006868', 'ROLE_ADMIN', 'Trụ sở chính FurniHome Tower, Hà Nội', 500, b'1', NOW()),
(2, 'vendor1', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym5p.D3xX9H29x66y24z0S', 'Nguyễn Hoàng Anh - QL Showroom Hà Nội', 'caugiay@furnihome.vn', '0912345678', 'ROLE_VENDOR', 'Showroom Cầu Giấy, Hà Nội', 200, b'1', NOW()),
(3, 'vendor2', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym5p.D3xX9H29x66y24z0S', 'Trần Minh Tú - QL Showroom TP.HCM', 'saigon@furnihome.vn', '0923456789', 'ROLE_VENDOR', 'Showroom Quận 1, TP.HCM', 200, b'1', NOW()),
(4, 'staff_hanoi', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym5p.D3xX9H29x66y24z0S', 'Lê Thu Trang - NV Bán hàng & Duyệt đơn', 'thutrang@furnihome.vn', '0944556677', 'ROLE_SALES_STAFF', 'Showroom Cầu Giấy, Hà Nội', 100, b'1', NOW()),
(5, 'tech_dung', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym5p.D3xX9H29x66y24z0S', 'Vũ Quốc Dũng - Kỹ thuật viên Bảo hành', 'quocdung.tech@furnihome.vn', '0977889900', 'ROLE_TECHNICIAN', 'Trung tâm bảo hành FurniHome Hà Nội', 100, b'1', NOW()),
(6, 'customer1', '$2a$10$8.UnVuG9HHgffUDAlk8qfOUVGkqRzgVym5p.D3xX9H29x66y24z0S', 'Phạm Hải Đăng', 'haidang.pham@gmail.com', '0987654321', 'ROLE_CUSTOMER', 'Căn hộ 12A05, Tòa S202 VinHomes Smart City, Hà Nội', 350, b'1', NOW());

-- Showrooms trong chuỗi FurniHome
INSERT INTO `shops` (`id`, `name`, `description`, `address`, `contact_email`, `contact_phone`, `logo_url`, `status`, `vendor_id`, `created_at`) VALUES
(1, 'FurniHome Grand Showroom Cầu Giấy (Hà Nội)', 'Đại siêu thị Nội thất & Gia dụng 2.500m² tại Hà Nội. Trưng bày hơn 500+ mẫu sofa, giường ngủ, bàn ăn mặt đá và thiết bị gia dụng nhà bếp chính hãng.', '120 Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Hà Nội', 'caugiay@furnihome.vn', '0912345678', 'https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=200', 'APPROVED', 2, NOW()),
(2, 'FurniHome Premium Showroom Quận 1 (TP.HCM)', 'Không gian trải nghiệm nội thất sang trọng & thiết bị gia dụng Smarthome thông minh tại trung tâm TP.HCM. Đội ngũ KTS tư vấn 3D miễn phí.', '68 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh', 'saigon@furnihome.vn', '0923456789', 'https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=200', 'APPROVED', 3, NOW());

-- Danh mục
INSERT INTO `categories` (`id`, `name`, `description`, `image_url`) VALUES
(1, 'Nội Thất Phòng Khách', 'Sofa da Ý cao cấp, bàn trà mặt đá phiến, kệ tivi gỗ sồi, ghế bập bênh thư giãn', 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600'),
(2, 'Nội Thất Phòng Ngủ', 'Giường ngủ gỗ óc chó, tủ quần áo cánh kính sang trọng, đệm lò xo túi cao cấp, bàn trang điểm LED', 'https://images.unsplash.com/photo-1616594039964-ae9021a400a0?w=600'),
(3, 'Bếp & Phòng Ăn', 'Bộ bàn ăn mặt đá Ceramic mở rộng, ghế ăn bọc da cao cấp, tủ bếp module thông minh, quầy bar mini', 'https://images.unsplash.com/photo-1617806118233-18e1de247200?w=600'),
(4, 'Thiết Bị Gia Dụng Nhà Bếp', 'Nồi chiên không dầu dung tích lớn, bếp từ đôi Inverter, máy rửa bát tự động, lò vi sóng đối lưu', 'https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=600');

-- Sản phẩm có SKU, Kích thước, Chất liệu, Thời hạn bảo hành
INSERT INTO `products` (`id`, `sku`, `name`, `description`, `price`, `stock_quantity`, `dimensions`, `material`, `warranty_months`, `image_url`, `status`, `category_id`, `shop_id`, `created_at`) VALUES
(1, 'SKU-SOFA-ML01', 'Sofa Da Bò Thật Ý Milano 3 Chỗ Ngồi Cao Cấp', 'Sản phẩm nội thất phòng khách chế tác từ da bò nhập khẩu Ý, đệm bọt biển mật độ cao chống lún.', 32900000.00, 15, '2800 x 950 x 850 mm', 'Khung gỗ sồi, Da bò Ý thật 100%', 36, 'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600', 'ACTIVE', 1, 1, NOW()),
(2, 'SKU-AIRFRY-HD98', 'Nồi Chiên Không Dầu Philips XXL 7.2L 2000W', 'Thiết bị gia dụng nhà bếp thông minh công nghệ Rapid CombiAir, 22 chức năng nấu tự động.', 4490000.00, 25, '340 x 320 x 410 mm', 'Thép không gỉ, Nhựa cao cấp cách nhiệt', 24, 'https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?w=600', 'ACTIVE', 4, 1, NOW()),
(3, 'SKU-DISHW-BOSCH', 'Máy Rửa Bát Độc Lập Bosch Seri 6 14 Bộ Zeolith', 'Công nghệ sấy khoáng chất Zeolith khô hoàn hảo, độ ồn 42dB siêu êm, tiết kiệm nước tối đa.', 23500000.00, 10, '600 x 600 x 845 mm', 'Inox chống bám vân tay', 36, 'https://images.unsplash.com/photo-1585837575652-267c041d77d4?w=600', 'ACTIVE', 4, 1, NOW());

-- Vouchers
INSERT INTO `vouchers` (`id`, `code`, `name`, `description`, `discount_type`, `discount_value`, `min_order_amount`, `max_discount_amount`, `active`, `created_at`) VALUES
(1, 'NOITHAT1TR', 'Giảm 1.000.000đ Combo Nội Thất', 'Áp dụng cho đơn hàng nội thất phòng khách từ 10.000.000đ', 'FIXED', 1000000.00, 10000000.00, NULL, b'1', NOW()),
(2, 'FREESHIPHOME', 'Miễn Phí Vận Chuyển Xe Tải', 'Hỗ trợ phí xe tải chở hàng nội thất cồng kềnh', 'FIXED', 300000.00, 5000000.00, NULL, b'1', NOW());

-- Site Settings
INSERT INTO `site_settings` (`id`, `site_name`, `logo_url`, `contact_email`, `contact_phone`, `address`, `hero_banner_text`, `footer_text`, `maintenance_mode`) VALUES
(1, 'FurniHome - Nội Thất & Gia Dụng Chuỗi Showroom', 'https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=200', 'hotro@furnihome.vn', '1800 6868', 'Hệ thống Showroom FurniHome toàn quốc: Hà Nội - Đà Nẵng - TP. Hồ Chí Minh', 'Hệ thống Chuỗi Showroom Nội Thất Cao Cấp & Thiết Bị Gia Dụng Thông Minh', '© 2026 FurniHome. Hệ thống Chuỗi Showroom Nội Thất & Thiết Bị Gia Dụng Toàn Quốc.', b'0');

-- Đơn hàng mẫu
INSERT INTO `orders` (`id`, `customer_id`, `recipient_name`, `recipient_phone`, `shipping_address`, `delivery_address_snapshot`, `note`, `total_amount`, `truck_shipping_fee`, `discount_amount`, `voucher_code`, `status`, `order_date`) VALUES
(1, 6, 'Phạm Hải Đăng', '0987654321', 'Căn hộ 12A05, Tòa S202 VinHomes Smart City, Hà Nội', 'Căn hộ 12A05, Tòa S202 VinHomes Smart City, Hà Nội', 'Giao chiều thứ 7 và khiêng lắp ráp tận phòng khách giúp mình', 36390000.00, 300000.00, 1300000.00, 'NOITHAT1TR', 'CONFIRMED', NOW());

-- Chi tiết đơn hàng
INSERT INTO `order_items` (`id`, `order_id`, `product_id`, `shop_id`, `quantity`, `price`, `subtotal`, `status`) VALUES
(1, 1, 1, 1, 1, 32900000.00, 32900000.00, 'CONFIRMED'),
(2, 1, 2, 1, 1, 4490000.00, 4490000.00, 'CONFIRMED');

-- Giao dịch Thanh toán (Payment)
INSERT INTO `payments` (`id`, `payment_code`, `order_id`, `amount`, `payment_method`, `status`, `transaction_ref`, `collector_name`, `payment_time`, `created_at`) VALUES
(1, 'PAY-20261030-001', 1, 36390000.00, 'VIETQR', 'PAID', 'FT26103099882211', NULL, NOW(), NOW());

-- Lệnh Xuất kho xe tải (WarehouseExport)
INSERT INTO `warehouse_exports` (`id`, `export_code`, `order_id`, `shop_id`, `shipping_provider`, `tracking_code`, `status`, `export_date`, `created_at`) VALUES
(1, 'LXK-HN-20261030-01', 1, 1, 'Đội xe tải FurniHome Logistics Cầu Giấy', 'LOG-TRUCK-88992', 'PACKED', NOW(), NOW());

-- Phiếu Giao hàng xe tải (DeliveryNote)
INSERT INTO `delivery_notes` (`id`, `delivery_note_code`, `warehouse_export_id`, `estimated_delivery_date`, `driver_name`, `truck_license_plate`, `delivery_notes`, `status`, `created_at`) VALUES
(1, 'PGH-20261030-001', 1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 'Nguyễn Văn Mạnh', '29H-882.35', 'Hàng sofa da bò cồng kềnh, cần 2 phụ xe khiêng thang máy lên tầng 12', 'SCHEDULED', NOW());

-- Thẻ Bảo hành điện tử (WarrantyCard - gắn theo từng Serial cụ thể của OrderItem)
INSERT INTO `warranty_cards` (`id`, `warranty_card_code`, `serial_number`, `product_id`, `order_item_id`, `customer_id`, `start_date`, `end_date`, `status`, `created_at`) VALUES
(1, 'TBH-SOFA-001', 'SN-MILANO-2026-88912', 1, 1, 6, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 36 MONTH), 'ACTIVE', NOW()),
(2, 'TBH-AFRY-002', 'SN-PHILIPS-XXL-99210', 2, 2, 6, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 24 MONTH), 'ACTIVE', NOW());

-- Phiếu Sửa chữa & Tiếp nhận Bảo hành mẫu (RepairTicket)
INSERT INTO `repair_tickets` (`id`, `ticket_code`, `warranty_card_id`, `technician_id`, `issue_description`, `warranty_type`, `repair_cost`, `status`, `receive_date`, `completed_date`) VALUES
(1, 'PSC-20261030-001', 2, 5, 'Nồi chiên không vào điện nguồn, cần kiểm tra bo mạch điều khiển Inverter', 'FREE', 0.00, 'INSPECTING', NOW(), NULL);

-- Đánh giá
INSERT INTO `reviews` (`id`, `rating`, `comment`, `created_at`, `product_id`, `user_id`) VALUES
(1, 5, 'Sofa da bò sờ rất êm tay, chất da mềm mại và đệm ngồi đàn hồi tốt không bị xẹp. Hai bạn nhân viên showroom Cầu Giấy giao và khiêng lên tầng 12 lắp ráp cẩn thận!', NOW(), 1, 6),
(2, 5, 'Nồi chiên không dầu Philips XXL nướng gà nguyên con vàng giòn thơm nức, ăn rất ngon miệng.', NOW(), 2, 6);
