-- ============================================================
-- FURNIHOME - SƠ ĐỒ LỚP UML ĐỒNG BỘ 23 BẢNG CƠ SỞ DỮ LIỆU
-- ============================================================
USE tmdd_db;

-- 1. Bảng ORDER_STATUSES (OrderStatus <<enumeration>>)
CREATE TABLE IF NOT EXISTS order_statuses (
  status_code VARCHAR(30) NOT NULL,
  status_name VARCHAR(50) NOT NULL,
  description VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (status_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO order_statuses (status_code, status_name, description) VALUES
('PENDING', 'Chờ xử lý', 'Đơn hàng mới tạo, đang chờ nhân viên bán hàng gọi xác nhận'),
('CONFIRMED', 'Đã xác nhận', 'Nhân viên đã xác nhận thông tin đơn hàng và địa chỉ giao'),
('PROCESSING', 'Đang đóng gói', 'Đơn hàng đang được kho xuất và đóng gói xe tải'),
('SHIPPING', 'Đang vận chuyển', 'Đội xe tải chuyên dụng đang giao và hỗ trợ lắp đặt tại nhà'),
('DELIVERED', 'Đã bàn giao', 'Khách hàng đã ký biên bản bàn giao và nghiệm thu xong'),
('CANCELLED', 'Đã hủy', 'Đơn hàng đã bị hủy theo yêu cầu');

-- 2. Bảng PAYMENT_STATUSES (PaymentStatus <<enumeration>>)
CREATE TABLE IF NOT EXISTS payment_statuses (
  status_code VARCHAR(30) NOT NULL,
  status_name VARCHAR(50) NOT NULL,
  description VARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (status_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO payment_statuses (status_code, status_name, description) VALUES
('UNPAID', 'Chưa thanh toán', 'Giao dịch chưa thanh toán tiền'),
('PENDING', 'Đang chờ xử lý', 'Giao dịch chuyển khoản đang chờ ngân hàng xác nhận webhook'),
('PAID', 'Đã thanh toán', 'Giao dịch đã nhận đủ tiền thành công'),
('REFUNDED', 'Đã hoàn tiền', 'Giao dịch đã được hoàn trả lại cho khách'),
('FAILED', 'Thất bại', 'Thanh toán không thành công do hủy hoặc lỗi mạng');

-- 3. Bảng CUSTOMERS (Kế thừa User)
CREATE TABLE IF NOT EXISTS customers (
  user_id BIGINT NOT NULL,
  customer_code VARCHAR(30) DEFAULT NULL,
  shipping_address VARCHAR(255) DEFAULT NULL,
  reward_points INT DEFAULT 0,
  membership_tier VARCHAR(30) DEFAULT 'STANDARD',
  PRIMARY KEY (user_id),
  CONSTRAINT fk_cust_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO customers (user_id, customer_code, shipping_address, reward_points, membership_tier)
SELECT id, CONCAT('KH-', LPAD(id, 5, '0')), shipping_address, reward_points, 'GOLD'
FROM users WHERE role = 'ROLE_CUSTOMER';

-- 4. Bảng SALES_STAFFS (Kế thừa User, thuộc Shop)
CREATE TABLE IF NOT EXISTS sales_staffs (
  user_id BIGINT NOT NULL,
  staff_code VARCHAR(30) NOT NULL,
  shop_id BIGINT DEFAULT NULL,
  position VARCHAR(50) DEFAULT 'Tư vấn viên nội thất',
  commission_rate DECIMAL(5,2) DEFAULT 2.50,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_staff_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_staff_shop FOREIGN KEY (shop_id) REFERENCES shops (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO sales_staffs (user_id, staff_code, shop_id, position, commission_rate)
SELECT u.id, CONCAT('NV-', LPAD(u.id, 4, '0')), (SELECT MIN(id) FROM shops), 'Tư vấn viên nội thất & gia dụng', 3.00
FROM users u WHERE u.role IN ('ROLE_STAFF', 'ROLE_VENDOR');

-- 5. Bảng TECHNICIANS (Kế thừa User)
CREATE TABLE IF NOT EXISTS technicians (
  user_id BIGINT NOT NULL,
  technician_id VARCHAR(30) NOT NULL,
  certification VARCHAR(100) DEFAULT 'Chứng chỉ kỹ thuật điện máy & mộc nội thất cao cấp',
  active_area VARCHAR(100) DEFAULT 'Hà Nội & lân cận',
  rating DECIMAL(3,2) DEFAULT 5.00,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_tech_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO technicians (user_id, technician_id, certification, active_area, rating)
SELECT id, CONCAT('KTV-', LPAD(id, 4, '0')), 'Kỹ thuật viên điện lạnh & nội thất thông minh', 'Hà Nội & Đà Nẵng', 4.95
FROM users WHERE role = 'ROLE_TECHNICIAN';

-- 6. Bảng ADMINS (Kế thừa User)
CREATE TABLE IF NOT EXISTS admins (
  user_id BIGINT NOT NULL,
  admin_level INT DEFAULT 1,
  department VARCHAR(50) DEFAULT 'Ban Giám Đốc FurniHome',
  PRIMARY KEY (user_id),
  CONSTRAINT fk_admin_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO admins (user_id, admin_level, department)
SELECT id, 1, 'Hội đồng quản trị FurniHome'
FROM users WHERE role = 'ROLE_ADMIN';

-- 7. Bảng CARTS (Giỏ hàng Customer 1 - 0..1 Cart)
CREATE TABLE IF NOT EXISTS carts (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL UNIQUE,
  subtotal DECIMAL(15,2) DEFAULT 0.00,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_cart_customer FOREIGN KEY (customer_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO carts (customer_id, subtotal)
SELECT id, 0.00 FROM users WHERE role = 'ROLE_CUSTOMER';

-- 8. Bảng CART_ITEMS (Hợp thành Cart 1 ◆ - 0..* CartItem)
CREATE TABLE IF NOT EXISTS cart_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  cart_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  unit_price DECIMAL(15,2) NOT NULL,
  subtotal DECIMAL(15,2) GENERATED ALWAYS AS (quantity * unit_price) STORED,
  PRIMARY KEY (id),
  CONSTRAINT fk_cartitem_cart FOREIGN KEY (cart_id) REFERENCES carts (id) ON DELETE CASCADE,
  CONSTRAINT fk_cartitem_prod FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. Bảng COD_PAYMENTS (Kế thừa Payment)
CREATE TABLE IF NOT EXISTS cod_payments (
  payment_id BIGINT NOT NULL,
  collector_name VARCHAR(100) DEFAULT 'Tài xế giao hàng xe tải FurniHome',
  cash_collected DECIMAL(15,2) DEFAULT 0.00,
  confirmed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (payment_id),
  CONSTRAINT fk_cod_payment FOREIGN KEY (payment_id) REFERENCES payments (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO cod_payments (payment_id, collector_name, cash_collected, confirmed_at)
SELECT id, 'Đội giao hàng lắp đặt FurniHome Logistics', amount, payment_time
FROM payments WHERE payment_method = 'COD';

-- 10. Bảng VIETQR_PAYMENTS (Kế thừa Payment)
CREATE TABLE IF NOT EXISTS vietqr_payments (
  payment_id BIGINT NOT NULL,
  beneficiary_bank VARCHAR(50) DEFAULT 'MBBank',
  account_number VARCHAR(30) DEFAULT '0912345678',
  qr_payload TEXT DEFAULT NULL,
  transaction_reference VARCHAR(100) DEFAULT NULL,
  PRIMARY KEY (payment_id),
  CONSTRAINT fk_vietqr_payment FOREIGN KEY (payment_id) REFERENCES payments (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT IGNORE INTO vietqr_payments (payment_id, beneficiary_bank, account_number, qr_payload, transaction_reference)
SELECT id, 'MBBank', '0912345678', '00020101021238580010A00000072701280006970422011409123456785204601153037045408', CONCAT('VQR-', id, '-', UNIX_TIMESTAMP())
FROM payments WHERE payment_method = 'VIETQR';
