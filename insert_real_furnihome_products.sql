-- =====================================================
-- CẬP NHẬT & BỔ SUNG 36 SẢN PHẨM THẬT TỪ HỆ THỐNG NỘI THẤT FURNI
-- =====================================================
USE tmdd_db;
SET NAMES 'utf8mb4';

INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SOFA-001', 'Ghế sofa tiếp khách nhỏ gọn', 'Ghế sofa tiếp khách nhỏ gọn phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm PVC, khung sắt sơn tĩnh điện màu đen. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 1560600, 21, 'Hình mô tả', 'Nệm PVC, khung sắt sơn tĩnh điện màu đen', 24, 'https://furni.vn/upload/files/sanpham/ghe-sofa-cafe-chan-sat-mau-xam-CS03002-P.png', 'ACTIVE', 1, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SOFA-002', 'Ghế sofa cafe có tay', 'Ghế sofa cafe có tay phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm PVC, khung sắt sơn tĩnh điện màu đen. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2419200, 27, 'Hình mô tả', 'Nệm PVC, khung sắt sơn tĩnh điện màu đen', 24, 'https://furni.vn/upload/files/sanpham/ghe-sofa-cafe-chan-sat-CS03001-P.png', 'ACTIVE', 1, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SOFA-003', 'Ghế xoay thư giãn cao cấp', 'Ghế xoay thư giãn cao cấp phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm bọc PVC, chân thép sơn tĩnh điện. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 4698000, 33, 'Hình mô tả', 'Nệm bọc PVC, chân thép sơn tĩnh điện', 12, 'https://furni.vn/upload/files/sanpham/ghe-thu-gian-phong-khach-hien-dai-CL16001-P.png', 'ACTIVE', 1, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SOFA-004', 'Ghế Sofa Đơn Sang Trọng', 'Ghế Sofa Đơn Sang Trọng phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung inox, PVC. Kích thước: 780*750*800. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 8100000, 39, '780*750*800', 'Khung inox, PVC', 24, 'https://www.furni.vn/upload/files/sanpham/BARCELONA-1P.jpg', 'ACTIVE', 1, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SOFA-005', 'Ghế sofa phòng khách thư giãn', 'Ghế sofa phòng khách thư giãn phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm PU, chân thép sơn tĩnh điện. Kích thước: 630 x 900 x 450 / 750 (mm) (Rộng x sâu x cao). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 4950000, 45, '630 x 900 x 450 / 750 (mm) (Rộng x sâu x cao)', 'Nệm PU, chân thép sơn tĩnh điện', 24, 'https://www.furni.vn/upload/files/CL1214-P-ghe-phong-khach-thu-gian-doc-sach.jpg', 'ACTIVE', 1, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SOFA-006', 'Ghế sofa đơn thư giãn', 'Ghế sofa đơn thư giãn phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm bọc PU cao cấp, chân thép sơn tĩnh điện màu đen. Kích thước: 880*770*910mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 5650000, 51, '880*770*910mm', 'Nệm bọc PU cao cấp, chân thép sơn tĩnh điện màu đen', 24, 'https://furni.vn/upload/files/sanpham/ghe-sofa-don-thu-gian-CL1215-P-xanh.jpg', 'ACTIVE', 1, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANTRA-001', 'Bàn trà decor mặt pha lê', 'Bàn trà decor mặt pha lê phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt pha lê, chân bàn inox mạ bóng. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2894400, 21, 'Hình mô tả', 'Mặt pha lê, chân bàn inox mạ bóng', 24, 'https://furni.vn/upload/files/sanpham/ban-decor-mat-pha-le-chan-inox-TS16008-05E.png', 'ACTIVE', 1, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANTRA-002', 'Bàn trà nhỏ hiện đại chân vàng', 'Bàn trà nhỏ hiện đại chân vàng phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá, chân bàn inox xi vàng. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2797200, 27, 'Hình mô tả', 'Mặt đá, chân bàn inox xi vàng', 24, 'https://furni.vn/upload/files/sanpham/ban-decor-goc-hien-dai-TS16003B-05E.png', 'ACTIVE', 1, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANTRA-003', 'Bàn trà nhỏ hiện đại', 'Bàn trà nhỏ hiện đại phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá, chân bàn inox mạ bóng. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2592000, 33, 'Hình mô tả', 'Mặt đá, chân bàn inox mạ bóng', 24, 'https://furni.vn/upload/files/sanpham/ban-decor-goc-hien-dai-TS16003-05E.png', 'ACTIVE', 1, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANTRA-004', 'Bàn decor trang trí hiện đại', 'Bàn decor trang trí hiện đại phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá, chân bàn inox mạ bóng. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2592000, 39, 'Hình mô tả', 'Mặt đá, chân bàn inox mạ bóng', 24, 'https://furni.vn/upload/files/sanpham/ban-decor-goc-hien-dai-TS16002-05E.png', 'ACTIVE', 1, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANTRA-005', 'Bộ bàn sofa tiếp khách', 'Bộ bàn sofa tiếp khách phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá phiến, chân sắt sơn tĩnh điện, có viền inox vàng. Kích thước: Bàn nhỏ : D600 x H520mm; Bàn lớn : D800 x H430mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 3390000, 45, 'Bàn nhỏ : D600 x H520mm; Bàn lớn : D800 x H430mm', 'Mặt đá phiến, chân sắt sơn tĩnh điện, có viền inox vàng', 24, 'https://furni.vn/upload/files/sanpham/bo-ban-goc-sofa-hien-dai-TS0971-06E.png', 'ACTIVE', 1, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANTRA-006', 'Bàn sofa đồng hồ cát mặt đá', 'Bàn sofa đồng hồ cát mặt đá phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá phiến, chân sắt sơn tĩnh điện, có viền inox vàng. Kích thước: D800*H430mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 1900000, 51, 'D800*H430mm', 'Mặt đá phiến, chân sắt sơn tĩnh điện, có viền inox vàng', 24, 'https://furni.vn/upload/files/sanpham/ban-goc-sofa-hien-dai-co-vien-vang-TS0972-08E.png', 'ACTIVE', 1, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANAN-001', 'Bàn Ăn Mặt Đá 1,8m', 'Bàn Ăn Mặt Đá 1,8m phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá nhân tạo trắng, chân gỗ sồi màu walnut. Kích thước: 1800*900*750H. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 6500000, 21, '1800*900*750H', 'Mặt đá nhân tạo trắng, chân gỗ sồi màu walnut', 24, 'https://www.furni.vn/upload/files/sanpham/B%E1%BB%99%20b%C3%A0n%20%C4%83n%20g%E1%BB%97%20m%E1%BA%B7t%20%C4%91%C3%A1%20sang%20tr%E1%BB%8Dng%20cho%20c%C4%83n%20h%E1%BB%99%20chung%20c%C6%B0%20cao%20c%E1%BA%A5p%20CONCORDE.jpg', 'ACTIVE', 3, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANAN-002', 'Bàn Ăn Gỗ Mặt Đá', 'Bàn Ăn Gỗ Mặt Đá phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá nhân tạo trắng, chân gỗ sồi màu walnut. Kích thước: 2200*900*750H. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 10500000, 27, '2200*900*750H', 'Mặt đá nhân tạo trắng, chân gỗ sồi màu walnut', 24, 'https://www.furni.vn/upload/files/sanpham/B%E1%BB%99%20b%C3%A0n%20%C4%83n%20g%E1%BB%97%20m%E1%BA%B7t%20%C4%91%C3%A1%20sang%20tr%E1%BB%8Dng%20cho%20c%C4%83n%20h%E1%BB%99%20chung%20c%C6%B0%20cao%20c%E1%BA%A5p%20CONCORDE.jpg', 'ACTIVE', 3, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANAN-003', 'Bàn ăn nhập Ý màu trắng 1m4', 'Bàn ăn nhập Ý màu trắng 1m4 phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt HPL trắng, cạnh màu đen, chân thép sơn tĩnh điện trắng. Kích thước: 1400*800*750. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 5670000, 33, '1400*800*750', 'Mặt HPL trắng, cạnh màu đen, chân thép sơn tĩnh điện trắng', 24, 'https://furni.vn/upload/files/sanpham/ban-cult-1m4-mau-xam_co_dien-nhap-khau-italia.jpg', 'ACTIVE', 3, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANAN-004', 'Bàn ăn cao cấp mặt đá HCM', 'Bàn ăn cao cấp mặt đá HCM phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Đá phiến hoặc đá cẩm thạch, chân inox mạ màu vàng gold. Kích thước: 1800 x 900 x 750 (mm). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 12500000, 39, '1800 x 900 x 750 (mm)', 'Đá phiến hoặc đá cẩm thạch, chân inox mạ màu vàng gold', 24, 'https://www.furni.vn/upload/files/TN-Luxury-1B-180E-ban-an-mat-da-chan-vang.jpg', 'ACTIVE', 3, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANAN-005', 'Bàn ăn mặt đá chân inox', 'Bàn ăn mặt đá chân inox phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Đá phiến hoặc đá cẩm thạch, chân inox mạ màu vàng gold. Kích thước: 1600 x 900 x 750 (mm). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 11500000, 45, '1600 x 900 x 750 (mm)', 'Đá phiến hoặc đá cẩm thạch, chân inox mạ màu vàng gold', 24, 'https://www.furni.vn/upload/files/TN-Luxury-1B-160E-mat-da-trang-van-may-nhap-khau.jpg', 'ACTIVE', 3, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-BANAN-006', 'Bàn ăn tân cổ điển mặt đá đẹp', 'Bàn ăn tân cổ điển mặt đá đẹp phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt đá phiến, viền + chân inox mạ màu vàng gold. Kích thước: D1500/800*H750 (mm). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 13900000, 51, 'D1500/800*H750 (mm)', 'Mặt đá phiến, viền + chân inox mạ màu vàng gold', 24, 'https://www.furni.vn/upload/files/TN-Luxury-150E-ban-an-mat-tron-xoay.jpg', 'ACTIVE', 3, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-GHEAN-001', 'Ghế cafe khung gỗ bọc nệm', 'Ghế cafe khung gỗ bọc nệm phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung gỗ ASH, nệm bọc vải hoặc simili. Kích thước: Đang cập nhật. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 1593000, 21, 'Đang cập nhật', 'Khung gỗ ASH, nệm bọc vải hoặc simili', 12, 'https://furni.vn/upload/files/sanpham/ghe-an-ghe-nha-hang-khung-go-nem-si-CN12-LEONA-P.png', 'ACTIVE', 3, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-GHEAN-002', 'Ghế nhà hàng hở lưng', 'Ghế nhà hàng hở lưng phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung gỗ ASH, nệm bọc vải hoặc simili. Kích thước: Đang cập nhật. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2079000, 27, 'Đang cập nhật', 'Khung gỗ ASH, nệm bọc vải hoặc simili', 12, 'https://furni.vn/upload/files/sanpham/ghe-nha-hang-khung-go-ash-nem-vai-CN12-Velix-P.png', 'ACTIVE', 3, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-GHEAN-003', 'Ghế ăn khung gỗ cao su', 'Ghế ăn khung gỗ cao su phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung gỗ cao su, nệm bọc vải hoặc simili. Kích thước: Đang cập nhật. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 1200000, 33, 'Đang cập nhật', 'Khung gỗ cao su, nệm bọc vải hoặc simili', 12, 'https://furni.vn/upload/files/sanpham/ghe-an-khung-go-cao-su-boc-vai-xanh-CN12-LEO-2-F.png', 'ACTIVE', 3, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-GHEAN-004', 'Ghế gỗ tiếp khách có tay', 'Ghế gỗ tiếp khách có tay phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung gỗ cao su, nệm bọc vải hoặc simili. Kích thước: Đang cập nhật. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 1377000, 39, 'Đang cập nhật', 'Khung gỗ cao su, nệm bọc vải hoặc simili', 12, 'https://furni.vn/upload/files/sanpham/ghe-nha-hang-cafe-co-tay-nem-den-CN12-Praha-2-P.png', 'ACTIVE', 3, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-GHEAN-005', 'Ghế ăn khung gỗ bọc vải', 'Ghế ăn khung gỗ bọc vải phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung gỗ ASH, nệm và lưng ghế bọc vải hoặc simili. Kích thước: 610 x 520 x 450/730mm (tham khảo). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2295000, 45, '610 x 520 x 450/730mm (tham khảo)', 'Khung gỗ ASH, nệm và lưng ghế bọc vải hoặc simili', 12, 'https://furni.vn/upload/files/sanpham/ghe-an-hien-dai-boc-vai-long-cuu-hien-dai-CN12-Ranite-A-F.png', 'ACTIVE', 3, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-GHEAN-006', 'Ghế gỗ nhà hàng lưng bo cong', 'Ghế gỗ nhà hàng lưng bo cong phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung gỗ ASH, nệm và lưng ghế bọc vải hoặc simili. Kích thước: 570 x 490 x 450/730mm (tham khảo). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 2187000, 51, '570 x 490 x 450/730mm (tham khảo)', 'Khung gỗ ASH, nệm và lưng ghế bọc vải hoặc simili', 12, 'https://furni.vn/upload/files/sanpham/ghe-an-hien-dai-boc-vai-long-cuu-sang-trong-CN12-Ranite-F.png', 'ACTIVE', 3, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-THUGIAN-001', 'Ghế thư giãn bọc vải', 'Ghế thư giãn bọc vải phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung ghế gỗ, chân sắt sơn tĩnh điện, nệm bọc vải.. Kích thước: 870*860*800. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 5850000, 21, '870*860*800', 'Khung ghế gỗ, chân sắt sơn tĩnh điện, nệm bọc vải.', 12, 'https://furni.vn/upload/files/sanpham/ghe-thu-gian-ghe-phong-khach-CL30001-P.png', 'ACTIVE', 2, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-THUGIAN-002', 'Ghế xoay thư giãn cao cấp', 'Ghế xoay thư giãn cao cấp phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm bọc PVC, chân thép sơn tĩnh điện. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 4698000, 27, 'Hình mô tả', 'Nệm bọc PVC, chân thép sơn tĩnh điện', 12, 'https://furni.vn/upload/files/sanpham/ghe-thu-gian-phong-khach-hien-dai-CL16001-P.png', 'ACTIVE', 2, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-THUGIAN-003', 'Ghế gỗ thư giãn cao cấp', 'Ghế gỗ thư giãn cao cấp phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Gỗ ASH, nệm ngồi & lưng tựa mây đan. Kích thước: 700*700*720. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 7450000, 33, '700*700*720', 'Gỗ ASH, nệm ngồi & lưng tựa mây đan', 12, 'https://www.furni.vn/upload/files/sanpham/Gh%E1%BA%BF%20th%C6%B0%20gi%C3%A3n%20%C4%91%E1%BA%B9p%20g%E1%BB%97%20m%C3%A2y%20%C4%91an%20%C4%91ay%20sang%20tr%E1%BB%8Dng%20cao%20c%E1%BA%A5p%20CH25.jpg', 'ACTIVE', 2, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-THUGIAN-004', 'Ghế xoay thư giãn hiện đại', 'Ghế xoay thư giãn hiện đại phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Thân bọc da công nghiệp, chân thép sơn tĩnh điện màu đen. Kích thước: 810*1000*890mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 6950000, 39, '810*1000*890mm', 'Thân bọc da công nghiệp, chân thép sơn tĩnh điện màu đen', 12, 'https://furni.vn/upload/files/sanpham/ghe-xoay-thu-gian-phong-khach-CL1216-P.jpg', 'ACTIVE', 2, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-THUGIAN-005', 'Ghế sofa phòng khách thư giãn', 'Ghế sofa phòng khách thư giãn phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm PU, chân thép sơn tĩnh điện. Kích thước: 630 x 900 x 450 / 750 (mm) (Rộng x sâu x cao). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 4950000, 45, '630 x 900 x 450 / 750 (mm) (Rộng x sâu x cao)', 'Nệm PU, chân thép sơn tĩnh điện', 24, 'https://www.furni.vn/upload/files/CL1214-P-ghe-phong-khach-thu-gian-doc-sach.jpg', 'ACTIVE', 2, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-THUGIAN-006', 'Ghế sofa đơn thư giãn', 'Ghế sofa đơn thư giãn phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nệm bọc PU cao cấp, chân thép sơn tĩnh điện màu đen. Kích thước: 880*770*910mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 5650000, 51, '880*770*910mm', 'Nệm bọc PU cao cấp, chân thép sơn tĩnh điện màu đen', 24, 'https://furni.vn/upload/files/sanpham/ghe-sofa-don-thu-gian-CL1215-P-xanh.jpg', 'ACTIVE', 2, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SANVUON-001', 'Bàn ghế nhôm đúc sang trọng', 'Bàn ghế nhôm đúc sang trọng phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Nhôm đúc sơn tĩnh điện. Kích thước: Bàn: 1800*1050*740mm. Ghế: 650*640*450-920mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 38950000, 21, 'Bàn: 1800*1050*740mm. Ghế: 650*640*450-920mm', 'Nhôm đúc sơn tĩnh điện', 24, 'https://www.furni.vn/upload/files/sanpham/bo-ban-ngoai-troi-8-ghe-co-dien-sang-trong-nhap-khau-TE2005-180A-CC2017-A.jpg', 'ACTIVE', 6, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SANVUON-002', 'Ghế ngoài trời xếp được', 'Ghế ngoài trời xếp được phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung ghế sắt sơn tĩnh điện, nan ghế nhựa giả gỗ. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 793800, 27, 'Hình mô tả', 'Khung ghế sắt sơn tĩnh điện, nan ghế nhựa giả gỗ', 12, 'https://furni.vn/upload/files/sanpham/ghe-san-vuon-xep-duoc-CC03002-T.png', 'ACTIVE', 6, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SANVUON-003', 'Bộ bàn sân thượng 6 ghế đẹp', 'Bộ bàn sân thượng 6 ghế đẹp phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung nhôm, mặt gỗ nhựa polywood. Kích thước: Bàn: 1600*900*730 mm / Ghế: 570*580*890 mm. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 14650000, 33, 'Bàn: 1600*900*730 mm / Ghế: 570*580*890 mm', 'Khung nhôm, mặt gỗ nhựa polywood', 24, 'https://furni.vn/upload/files/sanpham/bo-ban-san-thuong-6-ghe-dep-TE2042-160A.jpg', 'ACTIVE', 6, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SANVUON-004', 'Bộ bàn ăn ngoài trời hiện đại', 'Bộ bàn ăn ngoài trời hiện đại phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Bàn: Mặt bàn gỗ nhựa Polywood màu nâu. Khung bàn hợp kim nhôm sơn tĩnh điện màu đen/ Ghế: Khung. Kích thước: Bàn: 1600*900*730 (mm) / Ghế: 550 x 570 x 840 (mm). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 14650000, 39, 'Bàn: 1600*900*730 (mm) / Ghế: 550 x 570 x 840 (mm)', 'Bàn: Mặt bàn gỗ nhựa Polywood màu nâu. Khung bàn hợp kim nhôm sơn tĩnh điện màu đen/ Ghế: Khung', 24, 'https://www.furni.vn/upload/files/CC2029-bo-ban-6-ghe-san-vuon-ban-2042-nau.jpg', 'ACTIVE', 6, 2, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SANVUON-005', 'Bàn ăn ngoài trời khung nhôm', 'Bàn ăn ngoài trời khung nhôm phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Mặt bàn gỗ nhựa Polywood màu nâu. Khung bàn hợp kim nhôm sơn tĩnh điện màu đen.. Kích thước: 1600*900*730 (mm). Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 5950000, 45, '1600*900*730 (mm)', 'Mặt bàn gỗ nhựa Polywood màu nâu. Khung bàn hợp kim nhôm sơn tĩnh điện màu đen.', 24, 'https://www.furni.vn/upload/files/TE2042-150A-ban-an-ngoai-troi-khung-den-mat-polywood-nau.jpg', 'ACTIVE', 6, 3, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);
INSERT INTO products (sku, name, description, price, stock_quantity, dimensions, material, warranty_months, image_url, status, category_id, shop_id, created_at)
VALUES ('FURNI-SANVUON-006', 'Bàn nhà hàng bãi biển', 'Bàn nhà hàng bãi biển phong cách Bắc Âu Scandinavian sang trọng. Chất liệu: Khung sắt sơn tĩnh điện, mặt nhựa có lỗ. Kích thước: Hình mô tả. Sản phẩm trưng bày chính hãng tại Chuỗi Showroom FurniHome.', 5550000, 51, 'Hình mô tả', 'Khung sắt sơn tĩnh điện, mặt nhựa có lỗ', 24, 'https://furni.vn/upload/files/sanpham/ban-an-nha-hang-ngoai-troi-mat-nhua-TN10001-12S.png', 'ACTIVE', 6, 1, NOW())
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    description = VALUES(description),
    price = VALUES(price),
    dimensions = VALUES(dimensions),
    material = VALUES(material),
    image_url = VALUES(image_url),
    stock_quantity = VALUES(stock_quantity);