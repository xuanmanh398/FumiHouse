package com.mycompany.tmdd_java.config;

import com.mycompany.tmdd_java.entity.*;
import com.mycompany.tmdd_java.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ShopRepository shopRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ReviewRepository reviewRepository;
    private final VoucherRepository voucherRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           ShopRepository shopRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           ReviewRepository reviewRepository,
                           VoucherRepository voucherRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.shopRepository = shopRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.reviewRepository = reviewRepository;
        this.voucherRepository = voucherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        boolean needReseed = false;

        // Detect if database is empty or has old tech/fashion data
        if (categoryRepository.count() == 0 || productRepository.count() == 0) {
            needReseed = true;
        } else {
            for (Category c : categoryRepository.findAll()) {
                if ("Điện thoại - Máy tính".equalsIgnoreCase(c.getName()) || "Thời trang".equalsIgnoreCase(c.getName())) {
                    needReseed = true;
                    break;
                }
            }
        }

        if (needReseed) {
            System.out.println(">>> [FurniHome] Clearing legacy data and initializing Furniture & Home Appliances catalog...");
            orderItemRepository.deleteAll();
            orderRepository.deleteAll();
            reviewRepository.deleteAll();
            productRepository.deleteAll();
            shopRepository.deleteAll();
            categoryRepository.deleteAll();
            userRepository.deleteAll();
            voucherRepository.deleteAll();

            initFurniHomeData();
        } else {
            System.out.println(">>> [FurniHome] Database already initialized with Furniture & Home Appliances data. Total products: " + productRepository.count());
            seedVouchersIfNotExist();
        }
    }

    private void initFurniHomeData() {
        // 1. Create Categories for Furniture & Home Appliances
        Category catLiving = categoryRepository.save(new Category(
                "Nội Thất Phòng Khách",
                "Sofa da Ý cao cấp, bàn trà mặt đá phiến, kệ tivi gỗ sồi, ghế bập bênh thư giãn hiện đại",
                "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"
        ));

        Category catBedroom = categoryRepository.save(new Category(
                "Nội Thất Phòng Ngủ",
                "Giường ngủ gỗ óc chó, tủ quần áo cánh kính sang trọng, đệm lò xo túi cao cấp, bàn trang điểm LED",
                "https://images.unsplash.com/photo-1616594039964-ae9021a400a0?w=600"
        ));

        Category catDining = categoryRepository.save(new Category(
                "Bếp & Phòng Ăn",
                "Bộ bàn ăn mặt đá Ceramic mở rộng, ghế ăn bọc da cao cấp, tủ bếp module thông minh, quầy bar mini",
                "https://images.unsplash.com/photo-1617806118233-18e1de247200?w=600"
        ));

        Category catKitchenAppliances = categoryRepository.save(new Category(
                "Thiết Bị Gia Dụng Nhà Bếp",
                "Nồi chiên không dầu dung tích lớn, bếp từ đôi Inverter, máy rửa bát tự động, lò vi sóng đối lưu",
                "https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=600"
        ));

        Category catSmartHome = categoryRepository.save(new Category(
                "Gia Dụng Tiện Ích & Smarthome",
                "Robot hút bụi lau nhà tự đổ rác, máy lọc không khí thông minh, máy hút ẩm dân dụng, bàn ủi hơi nước",
                "https://images.unsplash.com/photo-1585659722983-3a675dabf23d?w=600"
        ));

        Category catLightingDecor = categoryRepository.save(new Category(
                "Đèn & Trang Trí Decor",
                "Đèn chùm pha lê nghệ thuật Bắc Âu, đèn cây góc sofa, gương soi đèn LED cảm ứng, thảm dệt tay",
                "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=600"
        ));

        Category catCombo = categoryRepository.save(new Category(
                "Combo Nội Thất & Gia Dụng",
                "Bộ sưu tập Combo trọn gói phòng khách, phòng ngủ, phòng ăn và smarthome tiết kiệm từ 15% - 25%",
                "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600"
        ));

        // 2. Create Users (Admin, 3 Store Managers for the Chain, 1 Customer)
        User admin = userRepository.save(new User(
                "admin",
                passwordEncoder.encode("admin123"),
                "Ban Giám Đốc Chuỗi FurniHome",
                "admin@furnihome.vn",
                "18006868",
                Role.ROLE_ADMIN
        ));

        User managerHanoi = userRepository.save(new User(
                "vendor1",
                passwordEncoder.encode("vendor123"),
                "Nguyễn Hoàng Anh - QL Chi Nhánh Hà Nội",
                "caugiay@furnihome.vn",
                "0912345678",
                Role.ROLE_VENDOR
        ));

        User managerSaigon = userRepository.save(new User(
                "vendor2",
                passwordEncoder.encode("vendor123"),
                "Trần Minh Tú - QL Chi Nhánh TP.HCM",
                "saigon@furnihome.vn",
                "0923456789",
                Role.ROLE_VENDOR
        ));

        User managerDanang = userRepository.save(new User(
                "vendor3",
                passwordEncoder.encode("vendor123"),
                "Lê Thanh Tùng - QL Chi Nhánh Đà Nẵng",
                "danang@furnihome.vn",
                "0934567890",
                Role.ROLE_VENDOR
        ));

        User customer1 = userRepository.save(new User(
                "customer1",
                passwordEncoder.encode("customer123"),
                "Phạm Hải Đăng (Khách Hàng)",
                "haidang.pham@gmail.com",
                "0987654321",
                Role.ROLE_CUSTOMER
        ));

        User staffHanoi = userRepository.save(new User(
                "staff_hanoi",
                passwordEncoder.encode("staff123"),
                "Lê Thu Trang (NV Bán Hàng & Duyệt Đơn)",
                "thutrang@furnihome.vn",
                "0944556677",
                Role.ROLE_SALES_STAFF
        ));

        User techDung = userRepository.save(new User(
                "tech_dung",
                passwordEncoder.encode("tech123"),
                "Vũ Quốc Dũng (Kỹ Thuật Viên Bảo Hành)",
                "quocdung.tech@furnihome.vn",
                "0977889900",
                Role.ROLE_TECHNICIAN
        ));

        // 3. Create Chain Showrooms (Shops)
        Shop showroomHanoi = new Shop(
                "FurniHome Grand Showroom Cầu Giấy (Hà Nội)",
                "Đại siêu thị Nội thất & Gia dụng 2.500m² tại Hà Nội. Trưng bày hơn 500+ mẫu sofa, giường ngủ, bàn ăn mặt đá và thiết bị gia dụng nhập khẩu Châu Âu chính hãng. Có bãi đỗ xe ô tô miễn phí.",
                "120 Cầu Giấy, Phường Quan Hoa, Quận Cầu Giấy, Hà Nội",
                "caugiay@furnihome.vn",
                "0912345678",
                managerHanoi,
                ShopStatus.APPROVED
        );
        showroomHanoi.setLogoUrl("https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=200");
        showroomHanoi = shopRepository.save(showroomHanoi);

        Shop showroomSaigon = new Shop(
                "FurniHome Premium Showroom Quận 1 (TP.HCM)",
                "Không gian trải nghiệm nội thất sang trọng & thiết bị gia dụng Smarthome thông minh tại trung tâm TP.HCM. Đội ngũ Kiến Trúc Sư tư vấn phối cảnh 3D miễn phí cho căn hộ & biệt thự.",
                "68 Nguyễn Huệ, Phường Bến Nghé, Quận 1, TP. Hồ Chí Minh",
                "saigon@furnihome.vn",
                "0923456789",
                managerSaigon,
                ShopStatus.APPROVED
        );
        showroomSaigon.setLogoUrl("https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?w=200");
        showroomSaigon = shopRepository.save(showroomSaigon);

        Shop showroomDanang = new Shop(
                "FurniHome Mega Mall Đà Nẵng",
                "Trung tâm phân phối nội thất và thiết bị nhà bếp hiện đại lớn nhất Miền Trung. Cam kết vận chuyển và lắp ráp tận nhà trong vòng 24 giờ tại khu vực Đà Nẵng, Quảng Nam, Huế.",
                "255 Nguyễn Văn Linh, Phường Vĩnh Trung, Quận Hải Châu, TP. Đà Nẵng",
                "danang@furnihome.vn",
                "0934567890",
                managerDanang,
                ShopStatus.APPROVED
        );
        showroomDanang.setLogoUrl("https://images.unsplash.com/photo-1524758631624-e2822e304c36?w=200");
        showroomDanang = shopRepository.save(showroomDanang);

        // 4. Products Catalogues for Furniture and Home Appliances
        List<Product> productsToSave = new ArrayList<>();

        // Living Room Catalog
        Object[][] livingCatalog = {
            {"Sofa Da Bò Thật Ý Milano 3 Chỗ Ngồi Cao Cấp", "32900000", "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600", "Sofa băng 3 chỗ ngồi bọc da bò nhập khẩu Ý, khung gỗ thông dầu sấy khô chống mối mọt, đệm mút D40 đàn hồi cao cấp, bảo hành da 5 năm."},
            {"Bàn Trà Mặt Đá Phiến Ceramic Khung Kim Loại Mạ Titan", "6800000", "https://images.unsplash.com/photo-1533779283484-84e14c8cbcf0?w=600", "Bàn trà đôi tròn mặt đá phiến Ceramic chịu nhiệt chống trầy xước va đập tuyệt đối, chân thép mạ vàng PVD phong cách sang trọng."},
            {"Kệ Tivi Gỗ Sồi Tự Nhiên Scandinavian 2m", "8500000", "https://images.unsplash.com/photo-1595428774223-ef52624120d2?w=600", "Kệ tivi phòng khách chế tác từ gỗ sồi Bắc Mỹ nhập khẩu, 4 ngăn kéo ray trượt giảm chấn êm ái, bề mặt sơn PU mờ 3 lớp chống ẩm mốc."},
            {"Ghế Thư Giãn Bập Bênh Bọc Vải Nỉ Lông Cừu Kèm Đôn", "4500000", "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=600", "Ghế thư giãn đọc sách bập bênh bọc lông cừu siêu mềm mịn, chân gỗ tự nhiên kết hợp khung thép carbon chịu lực đến 180kg."},
            {"Tủ Rượu Phòng Khách Cánh Kính Cường Lực Đèn LED Cảm Ứng", "18900000", "https://images.unsplash.com/photo-1594026112284-02bb6f3352fe?w=600", "Tủ trưng bày rượu vang và phụ kiện phòng khách cao cấp, cánh kính nhôm mạ đồng sang trọng, tích hợp đèn LED cảm biến chuyển động."},
            {"Ghế Sofa Góc Chữ L Bọc Vải Bỉ Chống Thấm Nước", "21500000", "https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?w=600", "Sofa góc L kích thước 2m8 x 1m7 phù hợp phòng khách căn hộ chung cư, chất vải công nghệ kháng khuẩn chống bám bụi và chống thấm nước."},
            {"Ghế Đôn Tròn Sofa Bọc Vải Nhung Chân Inox Mạ Vàng", "1200000", "https://images.unsplash.com/photo-1506898667547-42e22a468add?w=600", "Đôn tròn decor phòng khách tiện dụng, bọc nỉ nhung cao cấp đệm mút nguyên khối đàn hồi, đường kính 40cm cao 42cm."},
            {"Bàn Console Trang Trí Sảnh Phòng Khách Khung Thép Đen", "5200000", "https://images.unsplash.com/photo-1538688525198-9b88f6f53126?w=600", "Bàn gắn tường trang trí sảnh đón hoặc sau sofa, mặt đá trắng vân mây thanh lịch, thiết kế tối giản hiện đại."}
        };

        // Bedroom Catalog
        Object[][] bedroomCatalog = {
            {"Giường Ngủ Gỗ Óc Chó Tự Nhiên Dát Phản Liền Khối 1m8x2m", "28900000", "https://images.unsplash.com/photo-1616594039964-ae9021a400a0?w=600", "Giường đôi 1m8x2m làm từ 100% gỗ óc chó Bắc Mỹ vân gỗ cuộn sóng tuyệt đẹp, đầu giường bọc da microfiber êm ái, thang sắt hộp chịu lực."},
            {"Tủ Quần Áo Cánh Kính Khung Nhôm Anode Đèn LED 4 Cánh", "24500000", "https://images.unsplash.com/photo-1558997519-83ea9252def8?w=600", "Tủ áo thời thượng cánh kính xám khói cường lực chống vỡ, khung nhôm Anode chống xước, thùng gỗ MDF chống ẩm An Cường cao cấp."},
            {"Đệm Lò Xo Túi Độc Lập Cao Su Thiên Nhiên Dunlopillo 25cm", "16800000", "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=600", "Nệm lò xo túi độc lập không rung lắc khi xoay chuyển mình, lớp cao su Talasilver kháng khuẩn, vải áo nệm nhập khẩu Châu Âu êm dịu."},
            {"Bàn Trang Điểm Gỗ Sồi Kèm Gương LED Cảm Ứng 3 Chế Độ", "5800000", "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=600", "Bàn phấn hiện đại gỗ sồi tự nhiên, mặt kính chống bám phấn trang điểm, gương tròn LED chạm đổi màu ánh sáng (trắng, vàng, tự nhiên)."},
            {"Tủ Đầu Giường Tab Đôi 2 Ngăn Kéo Gỗ Tự Nhiên Chống Ẩm", "1850000", "https://images.unsplash.com/photo-1540518614846-7ede433c4550?w=600", "Tab đầu giường kiểu dáng Bắc Âu thanh lịch, 2 ngăn kéo đựng vật dụng cá nhân, phụ kiện tay nắm kim loại sang trọng."},
            {"Bộ Chăn Ga Gối Lụa Tencel 100s Kháng Khuẩn Thoáng Mát", "3200000", "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?w=600", "Bộ drap 4 món gồm 1 ga chun bọc, 1 vỏ chăn lồng ruột và 2 vỏ gối chất liệu sợi Tencel 100s dệt từ bột gỗ bạch đàn mềm mát mát lạnh mùa hè."}
        };

        // Dining Catalog
        Object[][] diningCatalog = {
            {"Bộ Bàn Ăn Mặt Đá Ceramic Chống Ố Kèm 6 Ghế Bọc Da Cao Cấp", "19800000", "https://images.unsplash.com/photo-1617806118233-18e1de247200?w=600", "Bộ bàn ăn 1m6 mặt đá Ceramic chống trầy chống ố rượu vang nước sốt, chân thép carbon sơn tĩnh điện kèm 6 ghế Monet bọc da êm ái."},
            {"Bàn Ăn Thông Minh Mở Rộng Kéo Dài 1m4 Đến 2m Mặt Kính", "12900000", "https://images.unsplash.com/photo-1577140917170-285929fb55b7?w=600", "Bàn ăn mở rộng cơ cấu trượt ray bánh răng thông minh, dễ dàng biến đổi từ 4 chỗ lên 8-10 chỗ khi gia đình có tiệc đãi khách."},
            {"Ghế Ăn Bọc Da PU Chân Sắt Sơn Tĩnh Điện Nhập Khẩu", "1450000", "https://images.unsplash.com/photo-1503602642458-232111445657?w=600", "Ghế ăn tựa lưng cong công thái học chống mỏi, bọc da PU cao cấp dễ lau chùi thức ăn dầu mỡ, độ bền trên 7 năm."},
            {"Tủ Bếp Module Thông Minh Gỗ Công Nghiệp An Cường", "7900000", "https://images.unsplash.com/photo-1556909212-d5b604d0c90d?w=600", "Tủ phụ để đồ nhà bếp tích hợp khay gia vị, ngăn để nồi chiên và lò vi sóng tiện nghi, bản lề hơi giảm chấn đóng mở nhẹ nhàng."},
            {"Xe Đẩy Phục Vụ Rượu & Thức Ăn Bếp Khung Inox Mạ Vàng", "3500000", "https://images.unsplash.com/photo-1590490360182-c33d57733427?w=600", "Xe đẩy 2 tầng có bánh xe khóa an toàn, mặt kính cường lực đen bóng, tiện lợi di chuyển món ăn từ bếp ra bàn tiệc."}
        };

        // Kitchen Appliances Catalog
        Object[][] kitchenAppliancesCatalog = {
            {"Nồi Chiên Không Dầu Điện Tử Philips XXL 7.2L 2000W", "4490000", "https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?w=600", "Nồi chiên Philips công nghệ Rapid Air loại bỏ 90% dầu mỡ thừa, dung tích cực đại 7.2 lít chiên nướng gà nguyên con 2kg, bảng cảm ứng 1 chạm."},
            {"Bếp Từ Đôi Inverter Bosch Mặt Kính Schott Ceran Đức", "17500000", "https://images.unsplash.com/photo-1556911220-e15b29be8c8f?w=600", "Bếp điện từ đôi âm nhập khẩu Đức công suất cực đại 4600W chức năng Booster đun sôi 2 lít nước trong 90 giây, tiết kiệm 35% điện năng."},
            {"Máy Rửa Bát Độc Lập Bosch Seri 6 Sấy Khí Zeolith 14 Bộ", "22900000", "https://images.unsplash.com/photo-1585837575652-267c041d77d4?w=600", "Máy rửa bát Bosch sức chứa 14 bộ bát đĩa Châu Âu, 8 chương trình rửa diệt khuẩn 99.9%, công nghệ sấy đá Zeolith khô cong ráo nước."},
            {"Lò Vi Sóng Điện Tử Tích Hợp Nướng Đối Lưu Sharp 28L", "3690000", "https://images.unsplash.com/photo-1585659722983-3a675dabf23d?w=600", "Lò vi sóng dung tích 28 lít nướng đối lưu nhiệt độ lên đến 240 độ C, 11 mức công suất, khóa an toàn trẻ em và rã đông theo trọng lượng."},
            {"Nồi Cơm Điện Cao Tần Cuckoo 1.8L Áp Suất Kép IH Hàn Quốc", "6890000", "https://images.unsplash.com/photo-1585515320310-259814833e62?w=600", "Nồi cơm áp suất cao tần Cuckoo công nghệ gia nhiệt từ trường IH 3 chiều, giữ trọn dưỡng chất hạt gạo dẻo ngon như cơm niêu truyền thống."},
            {"Máy Ép Chậm Hurom H400 Công Nghệ Tự Cắt Ép Nguyên Quả", "11500000", "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=600", "Máy ép hoa quả chậm Hurom tốc độ 70 vòng/phút không sinh nhiệt, giữ nguyên 98% vitamin enzym, trục ép thế hệ mới không dùng lưới cọ rửa siêu nhanh."},
            {"Máy Pha Cà Phê Tự Động DeLonghi Magnifica S Chuẩn Ý", "16900000", "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600", "Máy pha cafe Espresso tự xay hạt nguyên chất áp suất 15 bar, vòi đánh bọt sữa tạo kem Cappuccino và Latte thơm béo chuẩn hương vị quầy Bar."},
            {"Máy Xay Nấu Sữa Hạt Đa Năng Tefal Mastermix 1400W", "2890000", "https://images.unsplash.com/photo-1553530666-ba11a7da3888?w=600", "Máy làm sữa hạt cối thủy tinh chịu nhiệt Borosilicate 1.75L, lưỡi dao Powelix 6 cánh xay siêu mịn không cần lọc qua rây, 10 chế độ nấu tự động."}
        };

        // Smart Home Catalog
        Object[][] smartHomeCatalog = {
            {"Robot Hút Bụi Lau Nhà Dreame L20 Ultra Tự Động Giặt Giẻ", "18990000", "https://images.unsplash.com/photo-1558317374-067fb5f30001?w=600", "Robot hút bụi lực hút 7000Pa dẫn đầu, công nghệ cánh tay MopExtend lau sạch chân tường, trạm sạc tự đổ rác tự giặt giẻ sấy khô khí nóng."},
            {"Máy Lọc Không Khí Khử Khuẩn HEPA H13 Dyson Purifier Cool", "13490000", "https://images.unsplash.com/photo-1584622650111-993a426fbf0a?w=600", "Máy lọc không khí kết hợp quạt làm mát Dyson màng lọc 360 độ hút sạch 99.95% bụi siêu mịn PM0.1 khí độc Formaldehyde, điều khiển qua smartphone."},
            {"Máy Hút Ẩm Dân Dụng Thông Minh Kosmen 20L/Ngày", "5600000", "https://images.unsplash.com/photo-1581092160607-ee22621dd758?w=600", "Máy hút ẩm công nghệ máy nén Panasonic hoạt động siêu êm, công suất hút ẩm 20 lít/ngày chống nồm ẩm nấm mốc bảo vệ nội thất gỗ và đồ điện tử."},
            {"Bàn Là Hơi Nước Đứng Philips ComfortTouch 2000W", "3490000", "https://images.unsplash.com/photo-1489274495757-95c7c837b101?w=600", "Bàn ủi hơi nước cây đứng bình chứa 2L, công nghệ đầu ủi linh hoạt FlexHead ủi phẳng rèm cửa, đầm dạ hội, áo vest nhanh gấp 3 lần."},
            {"Quạt Tháp Không Cánh Lọc Không Khí Xiaomi Smart Tower Fan", "2190000", "https://images.unsplash.com/photo-1585338107529-13afc5f02586?w=600", "Quạt cây không cánh góc quay siêu rộng 150 độ gió thoảng tự nhiên không gây bạt hơi trẻ nhỏ, kết nối app Mi Home điều khiển giọng nói."}
        };

        // Decor & Lighting Catalog
        Object[][] decorCatalog = {
            {"Đèn Chùm Pha Lê Nghệ Thuật Bắc Âu Phòng Khách 15 Tay", "9800000", "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=600", "Đèn chùm hạt pha lê K9 tán sắc cầu vồng lộng lẫy, thân hợp kim mạ vàng 24K chống rỉ sét, tạo điểm nhấn đẳng cấp cho trần nhà phòng khách."},
            {"Đèn Cây Đứng Góc Sofa Chao Kim Loại Industrial", "1950000", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=600", "Đèn sàn đọc sách thân kim loại uốn cong tinh tế, chao đèn xoay 360 độ điều chỉnh hướng sáng, công tắc đạp chân tiện lợi."},
            {"Gương Soi Toàn Thân Vòm Đèn LED Cảm Ứng 60x160cm", "2450000", "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?w=600", "Gương phôi Bỉ tráng bạc 8 lớp soi nét chân thực không méo hình, viền nhôm xước mạ vàng gold, nút chạm cảm ứng tăng giảm độ sáng."},
            {"Thảm Trải Sàn Phòng Khách Dệt Tay Họa Tiết Trừu Tượng 2mx3m", "3800000", "https://images.unsplash.com/photo-1600121848594-d8644e57abab?w=600", "Thảm sofa nỉ ngắn dệt mật độ sợi cao êm ái chống trơn trượt, hoa văn phong cách nghệ thuật đương đại phù hợp căn hộ hiện đại."},
            {"Đồng Hồ Treo Tường Nghệ Thuật Mặt Đá Ceramic Kim Trôi Siêu Tĩnh", "1650000", "https://images.unsplash.com/photo-1563861826100-9cb868fdbe1c?w=600", "Đồng hồ trang trí tường đường kính 60cm mặt đá vân mây chống xước, bộ máy kim trôi Thụy Sĩ không phát tiếng động tích tắc khi ngủ."}
        };

        // Distribute items across the 3 chain showrooms
        Shop[] chainShowrooms = {showroomHanoi, showroomSaigon, showroomDanang};

        // Seed Living Room Products (multiplied to show rich store inventory)
        for (int i = 1; i <= 36; i++) {
            Object[] item = livingCatalog[(i - 1) % livingCatalog.length];
            String name = (String) item[0] + (i > livingCatalog.length ? " (Mẫu #" + i + ")" : "");
            BigDecimal price = new BigDecimal((String) item[1]);
            String img = (String) item[2];
            String desc = (String) item[3];
            Shop shop = chainShowrooms[(i - 1) % chainShowrooms.length];
            productsToSave.add(new Product(name, desc, price, 15 + (i % 20), img, catLiving, shop));
        }

        // Seed Bedroom Products
        for (int i = 1; i <= 30; i++) {
            Object[] item = bedroomCatalog[(i - 1) % bedroomCatalog.length];
            String name = (String) item[0] + (i > bedroomCatalog.length ? " (Mã BST #" + i + ")" : "");
            BigDecimal price = new BigDecimal((String) item[1]);
            String img = (String) item[2];
            String desc = (String) item[3];
            Shop shop = chainShowrooms[(i - 1) % chainShowrooms.length];
            productsToSave.add(new Product(name, desc, price, 12 + (i % 15), img, catBedroom, shop));
        }

        // Seed Dining Products
        for (int i = 1; i <= 25; i++) {
            Object[] item = diningCatalog[(i - 1) % diningCatalog.length];
            String name = (String) item[0] + (i > diningCatalog.length ? " (Phiên Bản #" + i + ")" : "");
            BigDecimal price = new BigDecimal((String) item[1]);
            String img = (String) item[2];
            String desc = (String) item[3];
            Shop shop = chainShowrooms[(i - 1) % chainShowrooms.length];
            productsToSave.add(new Product(name, desc, price, 10 + (i % 25), img, catDining, shop));
        }

        // Seed Kitchen Appliances Products
        for (int i = 1; i <= 36; i++) {
            Object[] item = kitchenAppliancesCatalog[(i - 1) % kitchenAppliancesCatalog.length];
            String name = (String) item[0] + (i > kitchenAppliancesCatalog.length ? " (Series #" + i + ")" : "");
            BigDecimal price = new BigDecimal((String) item[1]);
            String img = (String) item[2];
            String desc = (String) item[3];
            Shop shop = chainShowrooms[(i - 1) % chainShowrooms.length];
            productsToSave.add(new Product(name, desc, price, 20 + (i % 30), img, catKitchenAppliances, shop));
        }

        // Seed Smart Home Products
        for (int i = 1; i <= 25; i++) {
            Object[] item = smartHomeCatalog[(i - 1) % smartHomeCatalog.length];
            String name = (String) item[0] + (i > smartHomeCatalog.length ? " (Model #" + i + ")" : "");
            BigDecimal price = new BigDecimal((String) item[1]);
            String img = (String) item[2];
            String desc = (String) item[3];
            Shop shop = chainShowrooms[(i - 1) % chainShowrooms.length];
            productsToSave.add(new Product(name, desc, price, 15 + (i % 20), img, catSmartHome, shop));
        }

        // Seed Decor & Lighting Products
        for (int i = 1; i <= 25; i++) {
            Object[] item = decorCatalog[(i - 1) % decorCatalog.length];
            String name = (String) item[0] + (i > decorCatalog.length ? " (Art #" + i + ")" : "");
            BigDecimal price = new BigDecimal((String) item[1]);
            String img = (String) item[2];
            String desc = (String) item[3];
            Shop shop = chainShowrooms[(i - 1) % chainShowrooms.length];
            productsToSave.add(new Product(name, desc, price, 25 + (i % 20), img, catLightingDecor, shop));
        }

        List<Product> savedProducts = productRepository.saveAll(productsToSave);

        // 5. Create Sample Orders
        Order sampleOrder = new Order(
                customer1,
                "Phạm Hải Đăng",
                "0987654321",
                "Căn hộ 12A05, Tòa S202 VinHomes Smart City, Nam Từ Liêm, Hà Nội",
                "Giao hàng vào chiều thứ 7, liên hệ trước 30 phút để lắp đặt giúp mình nhé",
                new BigDecimal("37390000")
        );

        Product pSofa = savedProducts.get(0); // Sofa Da Bò Ý
        Product pFryer = savedProducts.get(91); // Nồi Chiên Không Dầu Philips XXL

        OrderItem item1 = new OrderItem(pSofa, showroomHanoi, 1, pSofa.getPrice());
        OrderItem item2 = new OrderItem(pFryer, showroomHanoi, 1, pFryer.getPrice());

        sampleOrder.addItem(item1);
        sampleOrder.addItem(item2);
        orderRepository.save(sampleOrder);

        // 6. Create Realistic Customer Reviews
        if (reviewRepository != null && savedProducts.size() > 0) {
            reviewRepository.save(new Review(
                    5,
                    "Sofa da sờ rất mềm mịn và mát, đệm ngồi êm ái không bị lún xẹp. Hai bạn kỹ thuật viên showroom Cầu Giấy giao và khiêng lên tầng 12 lắp ráp rất nhiệt tình, cẩn thận!",
                    customer1,
                    savedProducts.get(0)
            ));

            reviewRepository.save(new Review(
                    5,
                    "Bàn trà mặt đá phiến cực kỳ sang, đổ nước chè hay cà phê lau qua là sạch bóng. Rất hài lòng với sản phẩm của chuỗi FurniHome!",
                    customer1,
                    savedProducts.get(1)
            ));

            reviewRepository.save(new Review(
                    5,
                    "Nồi chiên không dầu Philips XXL nướng gà nguyên con chín vàng rụm, mỡ chảy xuống khay đáy ăn không bị ngấy. Đồ gia dụng chuẩn chính hãng bảo hành điện tử đầy đủ.",
                    customer1,
                    savedProducts.get(91)
            ));

            reviewRepository.save(new Review(
                    5,
                    "Robot Dreame hút bụi siêu sạch, trạm sạc tự giặt và sấy khô giẻ lau thơm tho không bị hôi. Giá tại showroom FurniHome đang ưu đãi tốt hơn các siêu thị điện máy khác.",
                    customer1,
                    savedProducts.get(127)
            ));
        }

        // 7. Seed Vouchers for Furniture & Home Appliances
        seedVouchersIfNotExist();

        System.out.println(">>> [FurniHome] Successfully seeded " + savedProducts.size() + " furniture & home appliances products into 3 showrooms!");
    }

    private void seedVouchersIfNotExist() {
        if (voucherRepository.count() == 0) {
            voucherRepository.save(new Voucher(
                    "NOITHAT1TR",
                    "Giảm 1.000.000đ Combo Nội Thất",
                    "Áp dụng cho đơn hàng nội thất phòng khách, phòng ngủ từ 10.000.000đ",
                    DiscountType.FIXED,
                    new BigDecimal("1000000"),
                    new BigDecimal("10000000"),
                    null
            ));

            voucherRepository.save(new Voucher(
                    "GIADUNG500K",
                    "Ưu Đãi Gia Dụng Bếp 500.000đ",
                    "Giảm 500.000đ cho đơn hàng thiết bị gia dụng nhà bếp từ 5.000.000đ",
                    DiscountType.FIXED,
                    new BigDecimal("500000"),
                    new BigDecimal("5000000"),
                    null
            ));

            voucherRepository.save(new Voucher(
                    "FURNIHOME10",
                    "Giảm 10% Toàn Bộ Đơn Hàng",
                    "Giảm 10% tối đa 300.000đ cho mọi đơn hàng từ 500.000đ",
                    DiscountType.PERCENTAGE,
                    new BigDecimal("10"),
                    new BigDecimal("500000"),
                    new BigDecimal("300000")
            ));

            voucherRepository.save(new Voucher(
                    "FREESHIPHOME",
                    "Miễn Phí Vận Chuyển & Lắp Đặt",
                    "Hỗ trợ phí vận chuyển và công lắp ráp tại nhà trị giá 150.000đ cho đơn từ 2.000.000đ",
                    DiscountType.FIXED,
                    new BigDecimal("150000"),
                    new BigDecimal("2000000"),
                    null
            ));

            System.out.println(">>> [FurniHome] Initialized discount vouchers for Furniture & Home Appliances successfully!");
        }
    }
}
