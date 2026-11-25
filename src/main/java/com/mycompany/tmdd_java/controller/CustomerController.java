package com.mycompany.tmdd_java.controller;

import com.mycompany.tmdd_java.entity.Order;
import com.mycompany.tmdd_java.entity.OrderStatus;
import com.mycompany.tmdd_java.entity.Product;
import com.mycompany.tmdd_java.entity.RepairTicket;
import com.mycompany.tmdd_java.entity.Review;
import com.mycompany.tmdd_java.entity.User;
import com.mycompany.tmdd_java.entity.WarrantyCard;
import com.mycompany.tmdd_java.repository.RepairTicketRepository;
import com.mycompany.tmdd_java.repository.WarrantyCardRepository;
import com.mycompany.tmdd_java.service.OrderService;
import com.mycompany.tmdd_java.service.ProductService;
import com.mycompany.tmdd_java.service.ReviewService;
import com.mycompany.tmdd_java.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final OrderService orderService;
    private final UserService userService;
    private final ProductService productService;
    private final ReviewService reviewService;
    private final PasswordEncoder passwordEncoder;
    private final WarrantyCardRepository warrantyCardRepository;
    private final RepairTicketRepository repairTicketRepository;

    public CustomerController(OrderService orderService,
                              UserService userService,
                              ProductService productService,
                              ReviewService reviewService,
                              PasswordEncoder passwordEncoder,
                              WarrantyCardRepository warrantyCardRepository,
                              RepairTicketRepository repairTicketRepository) {
        this.orderService = orderService;
        this.userService = userService;
        this.productService = productService;
        this.reviewService = reviewService;
        this.passwordEncoder = passwordEncoder;
        this.warrantyCardRepository = warrantyCardRepository;
        this.repairTicketRepository = repairTicketRepository;
    }

    // 1.3. QUẢN LÝ HỒ SƠ CÁ NHÂN (GET)
    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        model.addAttribute("user", customer);
        return "customer/profile";
    }

    // 1.3. CẬP NHẬT HỒ SƠ CÁ NHÂN (POST)
    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam(value = "fullName") String fullName,
                                @RequestParam(value = "email") String email,
                                @RequestParam(value = "phone", required = false) String phone,
                                RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        customer.setFullName(fullName);
        customer.setEmail(email);
        customer.setPhone(phone);
        userService.save(customer);

        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật hồ sơ cá nhân thành công!");
        return "redirect:/customer/profile";
    }

    // 1.3. ĐỔI MẬT KHẨU
    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam(value = "currentPassword") String currentPassword,
                                 @RequestParam(value = "newPassword") String newPassword,
                                 @RequestParam(value = "confirmPassword") String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        if (!passwordEncoder.matches(currentPassword, customer.getPassword())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu hiện tại không chính xác!");
            return "redirect:/customer/profile";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu xác nhận không trùng khớp!");
            return "redirect:/customer/profile";
        }

        if (newPassword.length() < 3) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu mới phải có ít nhất 3 ký tự!");
            return "redirect:/customer/profile";
        }

        customer.setPassword(passwordEncoder.encode(newPassword));
        userService.save(customer);

        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        return "redirect:/customer/profile";
    }

    // 1.4. QUẢN LÝ ĐỊA CHỈ GIAO HÀNG (GET)
    @GetMapping("/addresses")
    public String viewAddresses(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        model.addAttribute("user", customer);
        return "customer/addresses";
    }

    // 1.4. CẬP NHẬT ĐỊA CHỈ GIAO HÀNG (POST)
    @PostMapping("/addresses")
    public String updateAddress(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam(value = "shippingAddress") String shippingAddress,
                                RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        customer.setShippingAddress(shippingAddress);
        userService.save(customer);

        redirectAttributes.addFlashAttribute("successMessage", "Đã lưu địa chỉ nhận hàng mặc định thành công!");
        return "redirect:/customer/addresses";
    }

    // LỊCH SỬ ĐƠN HÀNG
    @GetMapping("/orders")
    public String customerOrders(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        List<Order> orders = orderService.findCustomerOrders(customer.getId());
        model.addAttribute("user", customer);
        model.addAttribute("orders", orders);
        return "customer/orders";
    }

    // CHI TIẾT ĐƠN HÀNG
    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable("id") Long id, @AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        Order order = orderService.findOrderById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng id: " + id));

        if (!order.getCustomer().getId().equals(customer.getId()) && !customer.getRole().name().equals("ROLE_ADMIN") && !customer.getRole().name().equals("ROLE_STAFF")) {
            throw new SecurityException("Bạn không có quyền xem đơn hàng này!");
        }

        model.addAttribute("user", customer);
        model.addAttribute("order", order);
        return "customer/order-detail";
    }

    // HỦY ĐƠN HÀNG (DÀNH CHO KHÁCH HÀNG KHI ĐƠN CÒN PENDING)
    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@PathVariable("id") Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        Order order = orderService.findOrderById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng id: " + id));

        if (!order.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("Bạn không có quyền hủy đơn hàng này!");
        }

        if (order.getStatus() != OrderStatus.PENDING) {
            redirectAttributes.addFlashAttribute("errorMessage", "Đơn hàng đã được xác nhận hoặc đang vận chuyển, không thể tự hủy!");
            return "redirect:/customer/orders";
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderService.saveOrder(order);

        redirectAttributes.addFlashAttribute("successMessage", "Đã hủy đơn hàng #" + id + " thành công!");
        return "redirect:/customer/orders";
    }

    // 2.4. ĐÁNH GIÁ SẢN PHẨM
    @PostMapping("/reviews/add")
    public String addReview(@RequestParam("productId") Long productId,
                            @RequestParam("rating") Integer rating,
                            @RequestParam("comment") String comment,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        Product product = productService.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại id: " + productId));

        Review review = new Review(rating, comment, customer, product);
        reviewService.save(review);

        redirectAttributes.addFlashAttribute("successMessage", "Cảm ơn bạn đã gửi đánh giá cho sản phẩm!");
        return "redirect:/products/" + productId;
    }

    // 2.5. QUẢN LÝ & YÊU CẦU BẢO HÀNH ĐIỆN TỬ
    @GetMapping("/warranty")
    public String viewCustomerWarranty(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        List<WarrantyCard> cards = warrantyCardRepository.findByCustomerIdWithDetails(customer.getId());
        List<RepairTicket> tickets = repairTicketRepository.findByCustomerIdWithDetails(customer.getId());

        model.addAttribute("user", customer);
        model.addAttribute("warrantyCards", cards);
        model.addAttribute("repairTickets", tickets);
        return "customer/warranty";
    }

    @PostMapping("/warranty/request")
    public String submitWarrantyRequest(@AuthenticationPrincipal UserDetails userDetails,
                                        @RequestParam("warrantyCardId") Long warrantyCardId,
                                        @RequestParam("issueDescription") String issueDescription,
                                        @RequestParam(value = "contactPhone", required = false) String contactPhone,
                                        @RequestParam(value = "supportAddress", required = false) String supportAddress,
                                        RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";
        User customer = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        WarrantyCard card = warrantyCardRepository.findById(warrantyCardId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thẻ bảo hành!"));

        if (card.getCustomer() == null || !card.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("Bạn không có quyền gửi yêu cầu cho thẻ bảo hành này!");
        }

        boolean inWarranty = card.getEndDate() == null || !card.getEndDate().isBefore(java.time.LocalDate.now());
        String warrantyType = inWarranty ? "FREE" : "PAID";

        StringBuilder fullDesc = new StringBuilder(issueDescription.trim());
        if (contactPhone != null && !contactPhone.isBlank()) {
            fullDesc.append(" | SĐT liên hệ: ").append(contactPhone.trim());
        }
        if (supportAddress != null && !supportAddress.isBlank()) {
            fullDesc.append(" | Địa chỉ hỗ trợ: ").append(supportAddress.trim());
        }

        String code = "SC-2026-" + String.format("%04d", (int) (repairTicketRepository.count() + 1));
        while (repairTicketRepository.findByTicketCode(code).isPresent()) {
            code = "SC-2026-" + String.format("%04d", (int) (Math.random() * 9000 + 1000));
        }

        RepairTicket ticket = new RepairTicket(code, card, fullDesc.toString(), warrantyType, java.math.BigDecimal.ZERO);
        repairTicketRepository.save(ticket);

        redirectAttributes.addFlashAttribute("successMessage",
                "Đã gửi yêu cầu bảo hành " + code + " thành công! Bộ phận kỹ thuật FurniHome sẽ liên hệ và hỗ trợ tận nhà trong 24h.");
        return "redirect:/customer/warranty";
    }
}
