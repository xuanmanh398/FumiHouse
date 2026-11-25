package com.mycompany.tmdd_java.controller;



import com.mycompany.tmdd_java.entity.*;

import com.mycompany.tmdd_java.repository.*;

import com.mycompany.tmdd_java.service.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;



import java.math.BigDecimal;

import java.math.RoundingMode;

import java.time.LocalDateTime;

import java.util.*;

import java.util.stream.Collectors;



@Controller

@RequestMapping("/admin")

public class AdminController {



    private final ShopService shopService;

    private final UserService userService;

    private final ProductService productService;

    private final OrderService orderService;

    private final CategoryService categoryService;

    private final SiteSettingService siteSettingService;

    private final VoucherRepository voucherRepository;

    private final ProductRepository productRepository;

    private final WarrantyCardRepository warrantyCardRepository;

    private final WarehouseExportRepository warehouseExportRepository;

    private final DeliveryNoteRepository deliveryNoteRepository;

    private final PasswordEncoder passwordEncoder;

    private final ComboItemRepository comboItemRepository;
    private final RepairTicketRepository repairTicketRepository;

    public AdminController(ShopService shopService,
                           UserService userService,
                           ProductService productService,
                           OrderService orderService,
                           CategoryService categoryService,
                           SiteSettingService siteSettingService,
                           VoucherRepository voucherRepository,
                           ProductRepository productRepository,
                           WarrantyCardRepository warrantyCardRepository,
                           WarehouseExportRepository warehouseExportRepository,
                           DeliveryNoteRepository deliveryNoteRepository,
                           PasswordEncoder passwordEncoder,
                           ComboItemRepository comboItemRepository,
                           RepairTicketRepository repairTicketRepository) {
        this.shopService = shopService;
        this.userService = userService;
        this.productService = productService;
        this.orderService = orderService;
        this.categoryService = categoryService;
        this.siteSettingService = siteSettingService;
        this.voucherRepository = voucherRepository;
        this.productRepository = productRepository;
        this.warrantyCardRepository = warrantyCardRepository;
        this.warehouseExportRepository = warehouseExportRepository;
        this.deliveryNoteRepository = deliveryNoteRepository;
        this.passwordEncoder = passwordEncoder;
        this.comboItemRepository = comboItemRepository;
        this.repairTicketRepository = repairTicketRepository;
    }



    public static class BestSellerDto {

        private Product product;

        private long totalSold;

        private BigDecimal totalRevenue;



        public BestSellerDto(Product product, long totalSold, BigDecimal totalRevenue) {

            this.product = product;

            this.totalSold = totalSold;

            this.totalRevenue = totalRevenue;

        }



        public Product getProduct() { return product; }

        public long getTotalSold() { return totalSold; }

        public BigDecimal getTotalRevenue() { return totalRevenue; }

    }



    public static class StaffPerformanceDto {

        private User staff;

        private long completedOrdersCount;

        private BigDecimal totalSales;

        private BigDecimal commission;

        private String rankBadge;



        public StaffPerformanceDto(User staff, long completedOrdersCount, BigDecimal totalSales, BigDecimal commission, String rankBadge) {

            this.staff = staff;

            this.completedOrdersCount = completedOrdersCount;

            this.totalSales = totalSales;

            this.commission = commission;

            this.rankBadge = rankBadge;

        }



        public User getStaff() { return staff; }

        public long getCompletedOrdersCount() { return completedOrdersCount; }

        public BigDecimal getTotalSales() { return totalSales; }

        public BigDecimal getCommission() { return commission; }

        public String getRankBadge() { return rankBadge; }

    }



    @GetMapping("/dashboard")

    public String dashboard(Model model) {

        List<User> allUsers = userService.findAllUsers();

        List<Order> allOrders = orderService.findAllOrders();

        List<Shop> allShops = shopService.findAllShops();

        List<Category> categories = categoryService.findAll();

        List<Product> allProducts = productService.findAllActive();



        long totalUsers = allUsers.size();

        long totalShops = shopService.countApprovedShops();

        long pendingShops = shopService.countPendingShops();

        long totalProducts = allProducts.size();

        BigDecimal totalPlatformRevenue = orderService.calculatePlatformRevenue();

        BigDecimal platformCommission = totalPlatformRevenue.multiply(new BigDecimal("0.05"));



        // 1. Order Status Counts

        long totalOrders = allOrders.size();

        long pendingOrdersCount = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.PENDING).count();

        long processingOrdersCount = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.PROCESSING || o.getStatus() == OrderStatus.CONFIRMED).count();

        long shippedOrdersCount = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.SHIPPING || o.getStatus() == OrderStatus.SHIPPED).count();

        long completedOrdersCount = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.DELIVERED).count();

        long cancelledOrdersCount = allOrders.stream().filter(o -> o.getStatus() == OrderStatus.CANCELLED).count();



        long denominator = totalOrders > 0 ? totalOrders : 1;

        int pendingPct = (int) Math.round((double) pendingOrdersCount * 100 / denominator);

        int processingPct = (int) Math.round((double) processingOrdersCount * 100 / denominator);

        int shippedPct = (int) Math.round((double) shippedOrdersCount * 100 / denominator);

        int completedPct = (int) Math.round((double) completedOrdersCount * 100 / denominator);

        int cancelledPct = (int) Math.round((double) cancelledOrdersCount * 100 / denominator);



        if (totalOrders == 0) {

            pendingPct = 10;

            shippedPct = 20;

            completedPct = 65;

            cancelledPct = 5;

        }



        // 2. Separate Customers & Staff

        List<User> customers = allUsers.stream()

                .filter(u -> u.getRole() == Role.ROLE_CUSTOMER)

                .collect(Collectors.toList());



        List<User> staffList = allUsers.stream()

                .filter(u -> u.getRole() == Role.ROLE_STAFF || u.getRole() == Role.ROLE_SALES_STAFF || u.getRole() == Role.ROLE_TECHNICIAN)

                .collect(Collectors.toList());



        // 3. Top Sales Staff Leaderboard

        List<StaffPerformanceDto> topStaff = new ArrayList<>();

        for (User st : staffList) {

            long completedCount = allOrders.stream()

                    .filter(o -> o.getStaff() != null && o.getStaff().getId().equals(st.getId()))

                    .count();

            BigDecimal sales = allOrders.stream()

                    .filter(o -> o.getStaff() != null && o.getStaff().getId().equals(st.getId()))

                    .map(Order::getTotalAmount)

                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal comm = sales.multiply(new BigDecimal("0.05"));

            topStaff.add(new StaffPerformanceDto(st, completedCount, sales, comm, ""));

        }

        topStaff.sort((a, b) -> b.getTotalSales().compareTo(a.getTotalSales()));

        for (int i = 0; i < topStaff.size(); i++) {

            String badge = (i == 0) ? "🥇 Top 1 Xuất Sắc" : ((i == 1) ? "🥈 Top 2" : ((i == 2) ? "🥉 Top 3" : ("Hạng " + (i + 1))));

            topStaff.set(i, new StaffPerformanceDto(topStaff.get(i).getStaff(), topStaff.get(i).getCompletedOrdersCount(), topStaff.get(i).getTotalSales(), topStaff.get(i).getCommission(), badge));

        }



        // 4. Best Selling Products

        Map<Long, Long> productSoldMap = new HashMap<>();

        Map<Long, BigDecimal> productRevenueMap = new HashMap<>();

        for (Order o : allOrders) {

            if (o.getItems() != null) {

                for (OrderItem item : o.getItems()) {

                    if (item.getProduct() != null) {

                        Long pId = item.getProduct().getId();

                        productSoldMap.put(pId, productSoldMap.getOrDefault(pId, 0L) + item.getQuantity());

                        BigDecimal sub = item.getSubtotal() != null ? item.getSubtotal() : item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

                        productRevenueMap.put(pId, productRevenueMap.getOrDefault(pId, BigDecimal.ZERO).add(sub));

                    }

                }

            }

        }

        List<BestSellerDto> bestSellers = new ArrayList<>();

        for (Product p : allProducts) {

            long sold = productSoldMap.getOrDefault(p.getId(), 0L);

            BigDecimal rev = productRevenueMap.getOrDefault(p.getId(), BigDecimal.ZERO);

            if (sold > 0) {

                bestSellers.add(new BestSellerDto(p, sold, rev));

            }

        }

        bestSellers.sort((a, b) -> Long.compare(b.getTotalSold(), a.getTotalSold()));

        if (bestSellers.size() > 5) {

            bestSellers = bestSellers.subList(0, 5);

        } else if (bestSellers.isEmpty()) {

            for (Product p : allProducts.stream().limit(5).toList()) {

                bestSellers.add(new BestSellerDto(p, 5L, p.getPrice().multiply(new BigDecimal("5"))));

            }

        }



        // 5. Low stock count (< 10)

        long lowStockCount = allProducts.stream()

                .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() < 10)

                .count();



        // 6. 6 months labels and revenues for Chart.js

        List<String> last6MonthsLabels = new ArrayList<>();

        List<BigDecimal> last6MonthsRevenues = new ArrayList<>();

        int nowMonth = LocalDateTime.now().getMonthValue();

        long[] demoCurve = {85000000L, 92000000L, 115000000L, 98000000L, 125000000L, 142850000L};

        for (int i = 5; i >= 0; i--) {

            int m = nowMonth - i;

            if (m <= 0) m += 12;

            last6MonthsLabels.add("Tháng " + m);

            final int targetM = m;

            BigDecimal mRev = allOrders.stream()

                    .filter(o -> o.getOrderDate() != null && o.getOrderDate().getMonthValue() == targetM)

                    .map(Order::getTotalAmount)

                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (mRev.compareTo(BigDecimal.ZERO) == 0) {

                mRev = new BigDecimal(demoCurve[5 - i]);

            }

            last6MonthsRevenues.add(mRev);

        }



        // 7. Recent orders

        List<Order> recentOrders = allOrders.stream().limit(6).collect(Collectors.toList());



        // 8. Add all to model

        model.addAttribute("totalUsers", totalUsers);

        model.addAttribute("totalOrders", totalOrders);

        model.addAttribute("totalProducts", totalProducts);

        model.addAttribute("totalPlatformRevenue", totalPlatformRevenue);

        model.addAttribute("platformCommission", platformCommission);

        model.addAttribute("pendingOrdersCount", pendingOrdersCount);

        model.addAttribute("processingOrdersCount", processingOrdersCount);

        model.addAttribute("shippedOrdersCount", shippedOrdersCount);

        model.addAttribute("completedOrdersCount", completedOrdersCount);

        model.addAttribute("cancelledOrdersCount", cancelledOrdersCount);

        model.addAttribute("pendingPct", pendingPct);

        model.addAttribute("processingPct", processingPct);

        model.addAttribute("shippedPct", shippedPct);

        model.addAttribute("completedPct", completedPct);

        model.addAttribute("cancelledPct", cancelledPct);



        model.addAttribute("lowStockCount", lowStockCount);

        model.addAttribute("last6MonthsLabels", last6MonthsLabels);

        model.addAttribute("last6MonthsRevenues", last6MonthsRevenues);

        model.addAttribute("recentOrders", recentOrders);



        model.addAttribute("orders", allOrders);

        model.addAttribute("products", allProducts);

        model.addAttribute("categories", categories);

        model.addAttribute("customers", customers);

        model.addAttribute("staffList", staffList);

        model.addAttribute("topStaff", topStaff);

        model.addAttribute("bestSellers", bestSellers);



        List<WarehouseExport> allWarehouseExports = warehouseExportRepository.findAllWithDetails();

        List<Long> exportedOrderIds = allWarehouseExports.stream()

                .filter(w -> w.getOrder() != null)

                .map(w -> w.getOrder().getId())

                .collect(Collectors.toList());



        List<Order> pendingExportOrders = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CONFIRMED || o.getStatus() == OrderStatus.PROCESSING)
                .filter(o -> !exportedOrderIds.contains(o.getId()))
                .collect(Collectors.toList());



        model.addAttribute("exportedOrderIds", exportedOrderIds);

        model.addAttribute("pendingExportOrders", pendingExportOrders);

        // Danh sách Combo & Các sản phẩm con cấu thành

        List<Product> combos = allProducts.stream()

                .filter(p -> p.getCategory() != null && (p.getCategory().getName().toLowerCase().contains("combo") || p.getCategory().getId() == 7L))

                .collect(Collectors.toList());



        List<ComboItem> allComboItems = comboItemRepository.findAll();

        Map<Long, List<ComboItem>> comboItemsMap = allComboItems.stream()

                .collect(Collectors.groupingBy(ci -> ci.getCombo().getId()));



        List<Product> nonComboProducts = allProducts.stream()

                .filter(p -> p.getCategory() == null || (!p.getCategory().getName().toLowerCase().contains("combo") && p.getCategory().getId() != 7L))

                .collect(Collectors.toList());



        model.addAttribute("combos", combos);

        model.addAttribute("comboItemsMap", comboItemsMap);

        model.addAttribute("nonComboProducts", nonComboProducts);



        model.addAttribute("vouchers", voucherRepository.findAll());

        model.addAttribute("warehouseExports", allWarehouseExports);

        model.addAttribute("deliveryNotes", deliveryNoteRepository.findAllWithDetails());

        model.addAttribute("warrantyCards", warrantyCardRepository.findAllWithDetails());
        model.addAttribute("repairTickets", repairTicketRepository.findAllWithDetails());

        model.addAttribute("setting", siteSettingService.getSiteSetting());

        model.addAttribute("newCategory", new Category());



        return "admin/dashboard";

    }



    // ==========================================

    // SEAMLESS REDIRECTS FOR FULL-PAGE URLS

    // ==========================================

    @GetMapping("/vendors")

    public String listVendors() { return "redirect:/admin/dashboard#tab=staff"; }



    @GetMapping("/categories")

    public String listCategories() { return "redirect:/admin/dashboard#tab=categories"; }



    @GetMapping("/users")

    public String listUsers() { return "redirect:/admin/dashboard#tab=customers"; }



    @GetMapping("/orders")

    public String listAllOrders() { return "redirect:/admin/dashboard#tab=orders"; }



    @GetMapping("/products")

    public String listProducts() { return "redirect:/admin/dashboard#tab=products"; }



    @GetMapping("/settings")

    public String viewSettings() { return "redirect:/admin/dashboard#tab=settings"; }



    @GetMapping("/combos")

    public String listCombos() { return "redirect:/admin/dashboard#tab=combos"; }



    // ==========================================

    // ACTIONS: ORDER STATUS UPDATE

    // ==========================================

    @PostMapping("/orders/{id}/status")

    public String updateOrderStatus(@PathVariable("id") Long id,

                                    @RequestParam("newStatus") OrderStatus newStatus,

                                    RedirectAttributes redirectAttributes) {

        Order order = orderService.findOrderById(id)

                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng id: " + id));



        // Kiểm tra quy tắc nghiệp vụ: Chỉ khi có phiếu xuất kho mới được chuyển sang SHIPPING (Đang giao hàng)

        boolean hasExport = warehouseExportRepository.findAll().stream()

                .anyMatch(w -> w.getOrder() != null && w.getOrder().getId().equals(order.getId()));



        if (newStatus == OrderStatus.SHIPPING && !hasExport) {

            redirectAttributes.addFlashAttribute("errorMessage", "Không thể chuyển sang 'Đang giao hàng'! Đơn #" + id + " chưa có Phiếu xuất kho & Đơn vận chuyển. Vui lòng bấm 'Xuất kho & Tạo đơn vận' trong tab Vận chuyển & Kho.");

            return "redirect:/admin/dashboard#tab=logistics";

        }



        order.setStatus(newStatus);

        orderService.saveOrder(order);



        if (newStatus == OrderStatus.CONFIRMED) {

            redirectAttributes.addFlashAttribute("successMessage", "Đã duyệt đơn hàng #" + id + "! Đơn đã được chuyển vào mục 'Chờ xuất kho & Tạo đơn vận' trong tab Vận chuyển & Kho.");

            return "redirect:/admin/dashboard#tab=logistics";

        }



        if (newStatus == OrderStatus.DELIVERED) {

            // Đồng bộ hoàn tất phiếu kho, đơn vận và kích hoạt bảo hành

            WarehouseExport we = warehouseExportRepository.findAll().stream()

                    .filter(w -> w.getOrder() != null && w.getOrder().getId().equals(order.getId()))

                    .findFirst().orElse(null);

            if (we != null) {

                we.setStatus("COMPLETED");

                warehouseExportRepository.save(we);

                final Long weId = we.getId();

                DeliveryNote dn = deliveryNoteRepository.findAll().stream()

                        .filter(d -> d.getWarehouseExport() != null && d.getWarehouseExport().getId().equals(weId))

                        .findFirst().orElse(null);

                if (dn != null) {

                    dn.setStatus("DELIVERED");

                    deliveryNoteRepository.save(dn);

                }

            }



            if (order.getItems() != null) {

                for (OrderItem item : order.getItems()) {

                    boolean hasCard = warrantyCardRepository.findAll().stream()

                            .anyMatch(wc -> wc.getOrderItem() != null && wc.getOrderItem().getId().equals(item.getId()));

                    if (!hasCard && item.getProduct() != null) {

                        int wMonths = item.getProduct().getWarrantyMonths() != null ? item.getProduct().getWarrantyMonths() : 24;

                        java.time.LocalDate sDate = order.getOrderDate() != null ? order.getOrderDate().toLocalDate() : java.time.LocalDate.now();

                        java.time.LocalDate eDate = sDate.plusMonths(wMonths);

                        String wCode = "BH-2026-" + String.format("%04d", item.getId());

                        String sn = "SN-FH-" + item.getProduct().getId() + "-" + item.getId();

                        WarrantyCard wc = new WarrantyCard(wCode, sn, item.getProduct(), item, order.getCustomer(), sDate, eDate);

                        warrantyCardRepository.save(wc);

                    }

                }

            }

        }



        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật đơn hàng #" + id + " thành " + newStatus + " thành công!");

        return "redirect:/admin/dashboard#tab=orders";

    }



    // ==========================================

    // ACTIONS: THÊM TRỰC TIẾP PHIẾU XUẤT KHO & ĐƠN VẬN TRÊN HỆ THỐNG

    // ==========================================

    @PostMapping("/logistics/create")

    public String createLogisticsDirectly(

            @RequestParam("orderId") Long orderId,

            @RequestParam(value = "shippingProvider", defaultValue = "FurniHome Logistics") String shippingProvider,

            @RequestParam(value = "driverName", defaultValue = "Trần Quốc Dũng") String driverName,

            @RequestParam(value = "truckLicensePlate", defaultValue = "29C-777.66") String truckLicensePlate,

            @RequestParam(value = "estimatedDeliveryDate", required = false) String estimatedDeliveryDate,

            @RequestParam(value = "deliveryNote", required = false) String deliveryNote,
            @RequestParam(value = "printAfter", defaultValue = "false") boolean printAfter,
            RedirectAttributes redirectAttributes) {

        shippingProvider = "FurniHome Logistics";



        Order order = orderService.findOrderById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + orderId));

        if (order.getStatus() == OrderStatus.PENDING || order.getStatus() == OrderStatus.CANCELLED) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng #" + orderId + " chưa được xác nhận hoặc đã hủy, không thể tạo phiếu xuất kho & đơn vận!");
            return "redirect:/admin/dashboard#tab=logistics";
        }



        Shop shop = (order.getItems() != null && !order.getItems().isEmpty())

                ? order.getItems().get(0).getShop() : shopService.findAllShops().get(0);



        // 1. Tạo Phiếu Xuất Kho

        WarehouseExport we = warehouseExportRepository.findAll().stream()

                .filter(w -> w.getOrder() != null && w.getOrder().getId().equals(order.getId()))

                .findFirst().orElse(null);



        if (we == null) {

            we = new WarehouseExport("XK-2026-" + String.format("%03d", order.getId()), order, shop, shippingProvider, "TRK-FH-" + String.format("%04d", order.getId()));

        } else {

            we.setShippingProvider(shippingProvider);

        }

        we.setStatus("DISPATCHED");

        we = warehouseExportRepository.save(we);



        // 2. Tạo Đơn Vận Chuyển

        final Long weId = we.getId();

        DeliveryNote dn = deliveryNoteRepository.findAll().stream()

                .filter(d -> d.getWarehouseExport() != null && d.getWarehouseExport().getId().equals(weId))

                .findFirst().orElse(null);



        java.time.LocalDate estDate = java.time.LocalDate.now().plusDays(2);

        if (estimatedDeliveryDate != null && !estimatedDeliveryDate.isBlank()) {

            try {

                estDate = java.time.LocalDate.parse(estimatedDeliveryDate);

            } catch (Exception ignored) {}

        }



        if (dn == null) {

            dn = new DeliveryNote("DN-2026-" + String.format("%03d", order.getId()), we, estDate, driverName, truckLicensePlate, deliveryNote != null ? deliveryNote : "Giao hàng và lắp ráp nội thất tận nhà");

        } else {

            dn.setDriverName(driverName);

            dn.setTruckLicensePlate(truckLicensePlate);

            dn.setEstimatedDeliveryDate(estDate);

            if (deliveryNote != null && !deliveryNote.isBlank()) {

                dn.setDeliveryNotes(deliveryNote);

            }

        }

        dn.setStatus("IN_TRANSIT");

        deliveryNoteRepository.save(dn);



        // 3. Tự động chuyển trạng thái đơn hàng sang SHIPPING (Đang giao hàng) theo đúng yêu cầu

        order.setStatus(OrderStatus.SHIPPING);

        orderService.saveOrder(order);



        redirectAttributes.addFlashAttribute("successMessage", "Đã tạo Phiếu xuất kho XK-2026-" + String.format("%03d", order.getId()) + " & Đơn vận chuyển DN-2026-" + String.format("%03d", order.getId()) + " thành công! Đơn hàng #" + orderId + " đã chính thức chuyển sang trạng thái ĐANG GIAO HÀNG.");
        if (printAfter) {
            return "redirect:/admin/dashboard?printOrderId=" + order.getId() + "#tab=logistics";
        }
        return "redirect:/admin/dashboard#tab=logistics";

    }



    // ==========================================

    // ACTIONS: CUSTOMER MANAGEMENT (Xem & Sửa)

    // ==========================================

    @PostMapping("/customers/update/{id}")

    public String updateCustomer(@PathVariable("id") Long id,

                                 @RequestParam("fullName") String fullName,

                                 @RequestParam("email") String email,

                                 @RequestParam("phone") String phone,

                                 @RequestParam(value = "shippingAddress", required = false) String shippingAddress,

                                 RedirectAttributes redirectAttributes) {

        User user = userService.findAllUsers().stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);

        if (user != null) {

            user.setFullName(fullName.trim());

            user.setEmail(email.trim());

            user.setPhone(phone.trim());

            user.setShippingAddress(shippingAddress);

            userService.save(user);

            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ khách hàng " + fullName + " thành công!");

        }

        return "redirect:/admin/dashboard#tab=customers";

    }



    @PostMapping("/users/toggle-status/{id}")

    public String toggleUserStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        userService.toggleUserStatus(id);

        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật trạng thái kích hoạt tài khoản thành công!");

        return "redirect:/admin/dashboard#tab=customers";

    }



    // ==========================================

    // ACTIONS: STAFF MANAGEMENT (Thêm, Xem, Sửa)

    // ==========================================

    @PostMapping("/staff/update/{id}")

    public String updateStaff(@PathVariable("id") Long id,

                              @RequestParam("fullName") String fullName,

                              @RequestParam("email") String email,

                              @RequestParam("phone") String phone,

                              @RequestParam("role") Role role,

                              RedirectAttributes redirectAttributes) {

        User user = userService.findAllUsers().stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);

        if (user != null) {

            user.setFullName(fullName.trim());

            user.setEmail(email.trim());

            user.setPhone(phone.trim());

            user.setRole(role);

            userService.save(user);

            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật nhân viên " + fullName + " thành công!");

        }

        return "redirect:/admin/dashboard#tab=staff";

    }



    @PostMapping("/staff/create")

    public String createStaff(@RequestParam("username") String username,

                              @RequestParam("password") String password,

                              @RequestParam("fullName") String fullName,

                              @RequestParam("email") String email,

                              @RequestParam("phone") String phone,

                              @RequestParam("role") Role role,

                              RedirectAttributes redirectAttributes) {

        try {

            User staff = new User();

            staff.setUsername(username.trim());

            staff.setPassword(passwordEncoder.encode(password.trim()));

            staff.setFullName(fullName.trim());

            staff.setEmail(email.trim());

            staff.setPhone(phone.trim());

            staff.setRole(role);

            staff.setEnabled(true);

            userService.save(staff);

            redirectAttributes.addFlashAttribute("successMessage", "Tạo tài khoản nhân viên " + fullName + " thành công!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: Tên đăng nhập hoặc Email đã tồn tại trong hệ thống!");

        }

        return "redirect:/admin/dashboard#tab=staff";

    }



    // ==========================================

    // ACTIONS: PRODUCT MANAGEMENT (Thêm, Sửa, Xóa)

    // ==========================================

    @PostMapping("/products/save")

    public String saveProduct(@RequestParam(value = "id", required = false) Long id,

                              @RequestParam("name") String name,

                              @RequestParam(value = "sku", required = false) String sku,

                              @RequestParam("categoryId") Long categoryId,

                              @RequestParam("price") BigDecimal price,

                              @RequestParam("stockQuantity") Integer stockQuantity,

                              @RequestParam(value = "dimensions", required = false) String dimensions,

                              @RequestParam(value = "material", required = false) String material,

                              @RequestParam(value = "warrantyMonths", defaultValue = "24") Integer warrantyMonths,

                              @RequestParam(value = "imageUrl", required = false) String imageUrl,

                              @RequestParam(value = "description", required = false) String description,

                              RedirectAttributes redirectAttributes) {

        Product product = id != null ? productRepository.findById(id).orElse(new Product()) : new Product();

        product.setName(name);

        if (sku != null && !sku.isBlank()) {

            product.setSku(sku.trim());

        } else if (product.getSku() == null) {

            product.setSku("FH-" + (System.currentTimeMillis() % 100000));

        }

        categoryService.findById(categoryId).ifPresent(product::setCategory);

        product.setPrice(price);

        product.setStockQuantity(stockQuantity);

        product.setDimensions(dimensions);

        product.setMaterial(material);

        product.setWarrantyMonths(warrantyMonths != null ? warrantyMonths : 24);

        if (imageUrl != null && !imageUrl.isBlank()) {

            product.setImageUrl(imageUrl.trim());

        } else if (product.getImageUrl() == null) {

            product.setImageUrl("/images/placeholder.jpg");

        }

        product.setDescription(description);

        product.setStatus(ProductStatus.ACTIVE);

        if (product.getShop() == null) {

            List<Shop> shops = shopService.findAllShops();

            if (!shops.isEmpty()) {

                product.setShop(shops.get(0));

            }

        }

        productRepository.save(product);

        redirectAttributes.addFlashAttribute("successMessage", (id != null ? "Cập nhật thông tin sản phẩm " : "Thêm mới sản phẩm ") + name + " thành công!");

        return "redirect:/admin/dashboard#tab=products";

    }



    @PostMapping("/products/delete/{id}")

    public String deleteProduct(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        try {

            productRepository.deleteById(id);

            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm thành công!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa sản phẩm vì đã có đơn hàng/bảo hành liên kết!");

        }

        return "redirect:/admin/dashboard#tab=products";

    }



    // ==========================================

    // ACTIONS: VOUCHER MANAGEMENT (Thêm, Bật/Tắt, Xóa)

    // ==========================================

    @PostMapping("/vouchers/save")

    public String saveVoucher(@RequestParam(value = "id", required = false) Long id,

                              @RequestParam("code") String code,

                              @RequestParam("name") String name,

                              @RequestParam(value = "description", required = false) String description,

                              @RequestParam("discountType") DiscountType discountType,

                              @RequestParam("discountValue") BigDecimal discountValue,

                              @RequestParam(value = "minOrderAmount", defaultValue = "0") BigDecimal minOrderAmount,

                              @RequestParam(value = "maxDiscountAmount", required = false) BigDecimal maxDiscountAmount,

                              RedirectAttributes redirectAttributes) {

        Voucher voucher = id != null ? voucherRepository.findById(id).orElse(new Voucher()) : new Voucher();

        voucher.setCode(code.trim().toUpperCase());

        voucher.setName(name.trim());

        voucher.setDescription(description);

        voucher.setDiscountType(discountType);

        voucher.setDiscountValue(discountValue);

        voucher.setMinOrderAmount(minOrderAmount != null ? minOrderAmount : BigDecimal.ZERO);

        voucher.setMaxDiscountAmount(maxDiscountAmount);

        voucher.setActive(true);

        voucherRepository.save(voucher);

        redirectAttributes.addFlashAttribute("successMessage", "Lưu mã giảm giá (voucher) " + code + " thành công!");

        return "redirect:/admin/dashboard#tab=vouchers";

    }



    @PostMapping("/vouchers/toggle/{id}")

    public String toggleVoucher(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        voucherRepository.findById(id).ifPresent(v -> {

            v.setActive(!v.isActive());

            voucherRepository.save(v);

            redirectAttributes.addFlashAttribute("successMessage", "Đã " + (v.isActive() ? "kích hoạt" : "tạm ngưng") + " voucher " + v.getCode());

        });

        return "redirect:/admin/dashboard#tab=vouchers";

    }



    @PostMapping("/vouchers/delete/{id}")

    public String deleteVoucher(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        voucherRepository.deleteById(id);

        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa voucher thành công!");

        return "redirect:/admin/dashboard#tab=vouchers";

    }



    // ==========================================

    // ACTIONS: CATEGORIES & SETTINGS

    // ==========================================

    @PostMapping("/categories/save")

    public String saveCategory(@ModelAttribute("category") Category category, RedirectAttributes redirectAttributes) {

        categoryService.save(category);

        redirectAttributes.addFlashAttribute("successMessage", "Lưu danh mục thành công!");

        return "redirect:/admin/dashboard#tab=categories";

    }



    @PostMapping("/categories/delete/{id}")

    public String deleteCategory(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {

        try {

            categoryService.deleteById(id);

            redirectAttributes.addFlashAttribute("successMessage", "Xóa danh mục thành công!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute("errorMessage", "Không thể xóa danh mục đang có sản phẩm!");

        }

        return "redirect:/admin/dashboard#tab=categories";

    }



    @PostMapping("/settings")

    public String saveSettings(@ModelAttribute("setting") SiteSetting setting, RedirectAttributes redirectAttributes) {

        siteSettingService.saveSiteSetting(setting);

        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật cấu hình website thành công!");

        return "redirect:/admin/dashboard#tab=settings";

    }



    // ==========================================

    // ACTIONS: QUẢN LÝ GÓI COMBO NỘI THẤT

    // ==========================================

    @PostMapping("/combos/save")

    public String saveCombo(@RequestParam(value = "id", required = false) Long id,

                            @RequestParam("name") String name,

                            @RequestParam("price") BigDecimal price,

                            @RequestParam(value = "description", required = false) String description,

                            @RequestParam(value = "imageUrl", required = false) String imageUrl,

                            @RequestParam(value = "warrantyMonths", defaultValue = "24") Integer warrantyMonths,

                            @RequestParam(value = "stockQuantity", defaultValue = "10") Integer stockQuantity,

                            @RequestParam(value = "subProductIds", required = false) List<Long> subProductIds,

                            @RequestParam(value = "quantities", required = false) List<Integer> quantities,

                            RedirectAttributes redirectAttributes) {



        Product combo;

        if (id != null) {

            combo = productService.findById(id)

                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Combo id: " + id));

        } else {

            combo = new Product();

            Category comboCategory = categoryService.findAll().stream()

                    .filter(c -> c.getName().toLowerCase().contains("combo") || c.getId() == 7L)

                    .findFirst()

                    .orElseGet(() -> categoryService.findAll().get(0));

            combo.setCategory(comboCategory);

            combo.setShop(shopService.findAllShops().get(0));

            combo.setSku("COMBO-" + (System.currentTimeMillis() % 10000));

            combo.setStatus(ProductStatus.ACTIVE);

        }



        combo.setName(name.trim());

        combo.setPrice(price);

        combo.setDescription(description);

        if (imageUrl != null && !imageUrl.isBlank()) {

            combo.setImageUrl(imageUrl.trim());

        } else if (combo.getImageUrl() == null) {

            combo.setImageUrl("https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=600");

        }

        combo.setWarrantyMonths(warrantyMonths);

        combo.setStockQuantity(stockQuantity);



        combo = productRepository.save(combo);



        // Lưu danh sách sản phẩm thành phần của combo

        comboItemRepository.deleteByComboId(combo.getId());

        if (subProductIds != null && !subProductIds.isEmpty()) {

            for (int i = 0; i < subProductIds.size(); i++) {

                Long subId = subProductIds.get(i);

                int qty = (quantities != null && i < quantities.size() && quantities.get(i) != null) ? quantities.get(i) : 1;

                Product subP = productService.findById(subId).orElse(null);

                if (subP != null) {

                    ComboItem item = new ComboItem(combo, subP, qty, subP.getName());

                    comboItemRepository.save(item);

                }

            }

        }



        redirectAttributes.addFlashAttribute("successMessage", "Lưu gói Combo \"" + name + "\" và cấu hình các sản phẩm thành phần thành công!");

        return "redirect:/admin/dashboard#tab=combos";

    }



    @PostMapping("/combos/delete/{id}")
    public String deleteCombo(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        comboItemRepository.deleteByComboId(id);
        productRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa gói Combo #" + id + " thành công!");
        return "redirect:/admin/dashboard#tab=combos";
    }

    @GetMapping("/orders/{id}/detail")
    @ResponseBody
    @Transactional(readOnly = true)
    public Map<String, Object> getOrderDetailJson(@PathVariable("id") Long id) {
        Order ord = orderService.findOrderById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng #" + id));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", ord.getId());
        res.put("orderCode", "#ORD-" + ord.getId());
        res.put("orderDate", ord.getOrderDate() != null ? ord.getOrderDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "");
        res.put("status", ord.getStatus() != null ? ord.getStatus().name() : "PENDING");
        res.put("recipientName", ord.getRecipientName());
        res.put("recipientPhone", ord.getRecipientPhone());
        res.put("shippingAddress", ord.getShippingAddress());
        res.put("note", ord.getNote() != null ? ord.getNote() : "");
        res.put("totalAmount", ord.getTotalAmount() != null ? ord.getTotalAmount() : BigDecimal.ZERO);
        res.put("discountAmount", ord.getDiscountAmount() != null ? ord.getDiscountAmount() : BigDecimal.ZERO);
        res.put("truckShippingFee", ord.getTruckShippingFee() != null ? ord.getTruckShippingFee() : BigDecimal.ZERO);
        res.put("voucherCode", ord.getVoucherCode() != null ? ord.getVoucherCode() : "");

        if (ord.getCustomer() != null) {
            res.put("customerName", ord.getCustomer().getFullName());
            res.put("customerEmail", ord.getCustomer().getEmail());
            res.put("customerPhone", ord.getCustomer().getPhone());
        } else {
            res.put("customerName", ord.getRecipientName());
            res.put("customerEmail", "");
            res.put("customerPhone", ord.getRecipientPhone());
        }
        res.put("staffName", ord.getStaff() != null ? ord.getStaff().getFullName() : "Chưa gán");

        List<Map<String, Object>> itemList = new ArrayList<>();
        if (ord.getItems() != null) {
            for (OrderItem item : ord.getItems()) {
                Map<String, Object> m = new LinkedHashMap<>();
                Product p = item.getProduct();
                m.put("productId", p != null ? p.getId() : null);
                m.put("productName", p != null ? p.getName() : "Sản phẩm");
                m.put("sku", p != null && p.getSku() != null ? p.getSku() : "");
                m.put("imageUrl", p != null && p.getImageUrl() != null ? p.getImageUrl() : "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=100");
                m.put("quantity", item.getQuantity());
                m.put("price", item.getPrice());
                m.put("subtotal", item.getSubtotal());

                if (p != null) {
                    List<ComboItem> comboItems = comboItemRepository.findByComboId(p.getId());
                    if (comboItems != null && !comboItems.isEmpty()) {
                        List<Map<String, Object>> compList = new ArrayList<>();
                        int orderQty = item.getQuantity() != null ? item.getQuantity() : 1;
                        for (ComboItem ci : comboItems) {
                            if (ci.getSubProduct() != null) {
                                Map<String, Object> cm = new LinkedHashMap<>();
                                int qtyPerCombo = ci.getQuantity() != null ? ci.getQuantity() : 1;
                                cm.put("subProductId", ci.getSubProduct().getId());
                                cm.put("subProductName", ci.getSubProduct().getName());
                                cm.put("subSku", ci.getSubProduct().getSku() != null ? ci.getSubProduct().getSku() : "");
                                cm.put("quantityPerCombo", qtyPerCombo);
                                cm.put("totalExportQty", qtyPerCombo * orderQty);
                                cm.put("subPrice", ci.getSubProduct().getPrice());
                                compList.add(cm);
                            }
                        }
                        m.put("comboComponents", compList);
                    }
                }
                itemList.add(m);
            }
        }
        res.put("items", itemList);

        WarehouseExport we = warehouseExportRepository.findAllWithDetails().stream()
                .filter(w -> w.getOrder() != null && w.getOrder().getId().equals(ord.getId()))
                .findFirst().orElse(null);
        if (we != null) {
            Map<String, Object> weMap = new LinkedHashMap<>();
            weMap.put("exportCode", we.getExportCode());
            weMap.put("trackingCode", we.getTrackingCode());
            weMap.put("shippingProvider", we.getShippingProvider());
            weMap.put("status", we.getStatus());
            weMap.put("exportDate", we.getExportDate() != null ? we.getExportDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "");
            res.put("warehouseExport", weMap);

            DeliveryNote dn = we.getDeliveryNote();
            if (dn != null) {
                Map<String, Object> dnMap = new LinkedHashMap<>();
                dnMap.put("deliveryNoteCode", dn.getDeliveryNoteCode());
                dnMap.put("driverName", dn.getDriverName());
                dnMap.put("truckLicensePlate", dn.getTruckLicensePlate());
                dnMap.put("estimatedDeliveryDate", dn.getEstimatedDeliveryDate() != null ? dn.getEstimatedDeliveryDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
                dnMap.put("status", dn.getStatus());
                res.put("deliveryNote", dnMap);
            }
        }
        return res;
    }

    // ==========================================
    // ACTIONS: QUẢN LÝ BẢO HÀNH & PHIẾU SỬA CHỮA
    // ==========================================
    @PostMapping("/warranty/tickets/{id}/assign")
    public String assignWarrantyTechnician(@PathVariable("id") Long id,
                                           @RequestParam("technicianId") Long technicianId,
                                           RedirectAttributes redirectAttributes) {
        RepairTicket ticket = repairTicketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiếu bảo hành #" + id));
        User tech = userService.findAllUsers().stream()
                .filter(u -> u.getId().equals(technicianId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên kỹ thuật #" + technicianId));

        ticket.assignTechnician(tech);
        repairTicketRepository.save(ticket);

        redirectAttributes.addFlashAttribute("successMessage",
                "Đã tiếp nhận phiếu bảo hành " + ticket.getTicketCode() + " và phân công kỹ thuật viên " + tech.getFullName() + "!");
        return "redirect:/admin/dashboard#tab=logistics";
    }

    @PostMapping("/warranty/tickets/{id}/complete")
    public String completeWarrantyTicket(@PathVariable("id") Long id,
                                         @RequestParam(value = "repairCost", defaultValue = "0") BigDecimal repairCost,
                                         RedirectAttributes redirectAttributes) {
        RepairTicket ticket = repairTicketRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiếu bảo hành #" + id));

        if (repairCost != null && repairCost.compareTo(BigDecimal.ZERO) > 0) {
            ticket.setRepairCost(repairCost);
        }
        ticket.finishRepair();
        repairTicketRepository.save(ticket);

        redirectAttributes.addFlashAttribute("successMessage",
                "Đã hoàn tất xử lý bảo hành cho phiếu " + ticket.getTicketCode() + "!");
        return "redirect:/admin/dashboard#tab=logistics";
    }

    @PostMapping("/warranty/cards/{id}/extend")
    public String extendWarrantyCard(@PathVariable("id") Long id,
                                     @RequestParam(value = "months", defaultValue = "12") int months,
                                     RedirectAttributes redirectAttributes) {
        WarrantyCard card = warrantyCardRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thẻ bảo hành #" + id));
        card.extendWarranty(months);
        warrantyCardRepository.save(card);

        redirectAttributes.addFlashAttribute("successMessage",
                "Đã gia hạn thẻ bảo hành " + card.getWarrantyCardCode() + " thêm " + months + " tháng!");
        return "redirect:/admin/dashboard#tab=logistics";
    }

}

