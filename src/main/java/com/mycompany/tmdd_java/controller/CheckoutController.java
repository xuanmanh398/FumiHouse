package com.mycompany.tmdd_java.controller;

import com.mycompany.tmdd_java.dto.CartDto;
import com.mycompany.tmdd_java.entity.User;
import com.mycompany.tmdd_java.entity.Voucher;
import com.mycompany.tmdd_java.service.CartService;
import com.mycompany.tmdd_java.service.OrderService;
import com.mycompany.tmdd_java.service.UserService;
import com.mycompany.tmdd_java.service.VoucherService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final CartService cartService;
    private final OrderService orderService;
    private final UserService userService;
    private final VoucherService voucherService;

    public CheckoutController(CartService cartService,
                              OrderService orderService,
                              UserService userService,
                              VoucherService voucherService) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.userService = userService;
        this.voucherService = voucherService;
    }

    @GetMapping
    public String checkoutPage(@AuthenticationPrincipal UserDetails userDetails,
                               HttpSession session,
                               Model model) {
        CartDto cart = cartService.getCart(session);
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        BigDecimal totalAmount = cart.getTotalAmount();
        BigDecimal discountAmount = BigDecimal.ZERO;
        Voucher appliedVoucher = null;

        String code = (String) session.getAttribute("appliedVoucherCode");
        if (code != null && !code.isBlank()) {
            Optional<Voucher> voucherOpt = voucherService.findByCode(code);
            if (voucherOpt.isPresent()) {
                Voucher v = voucherOpt.get();
                if (v.getMinOrderAmount() == null || totalAmount.compareTo(v.getMinOrderAmount()) >= 0) {
                    appliedVoucher = v;
                    discountAmount = voucherService.calculateDiscount(v, totalAmount);
                } else {
                    // Remove if no longer meets min order amount
                    session.removeAttribute("appliedVoucherCode");
                }
            } else {
                session.removeAttribute("appliedVoucherCode");
            }
        }

        BigDecimal finalAmount = totalAmount.subtract(discountAmount);
        if (finalAmount.compareTo(BigDecimal.ZERO) < 0) {
            finalAmount = BigDecimal.ZERO;
        }

        List<Voucher> availableVouchers = voucherService.getActiveVouchers();

        model.addAttribute("cart", cart);
        model.addAttribute("user", user);
        model.addAttribute("appliedVoucher", appliedVoucher);
        model.addAttribute("discountAmount", discountAmount);
        model.addAttribute("finalAmount", finalAmount);
        model.addAttribute("availableVouchers", availableVouchers);

        return "checkout/index";
    }

    @PostMapping("/apply-voucher")
    public String applyVoucher(@RequestParam("voucherCode") String voucherCode,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        CartDto cart = cartService.getCart(session);
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng nhập mã giảm giá!");
            return "redirect:/checkout";
        }

        String code = voucherCode.trim().toUpperCase();
        Optional<Voucher> voucherOpt = voucherService.findByCode(code);

        if (voucherOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mã giảm giá '" + code + "' không tồn tại hoặc đã hết hạn!");
            return "redirect:/checkout";
        }

        Voucher voucher = voucherOpt.get();
        BigDecimal cartTotal = cart.getTotalAmount();

        if (voucher.getMinOrderAmount() != null && cartTotal.compareTo(voucher.getMinOrderAmount()) < 0) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Mã giảm giá '" + code + "' chỉ áp dụng cho đơn hàng từ " +
                    String.format("%,.0f", voucher.getMinOrderAmount()) + " VNĐ!");
            return "redirect:/checkout";
        }

        session.setAttribute("appliedVoucherCode", code);
        redirectAttributes.addFlashAttribute("successMessage", "Áp dụng mã giảm giá '" + code + "' thành công!");
        return "redirect:/checkout";
    }

    @PostMapping("/remove-voucher")
    public String removeVoucher(HttpSession session, RedirectAttributes redirectAttributes) {
        session.removeAttribute("appliedVoucherCode");
        redirectAttributes.addFlashAttribute("infoMessage", "Đã hủy áp dụng mã giảm giá.");
        return "redirect:/checkout";
    }

    @PostMapping("/process")
    public String processCheckout(@AuthenticationPrincipal UserDetails userDetails,
                                  @RequestParam("recipientName") String recipientName,
                                  @RequestParam("phone") String phone,
                                  @RequestParam("address") String address,
                                  @RequestParam(value = "note", required = false) String note,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        CartDto cart = cartService.getCart(session);
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("Người dùng không tồn tại"));

        BigDecimal totalAmount = cart.getTotalAmount();
        BigDecimal discountAmount = BigDecimal.ZERO;
        String voucherCode = (String) session.getAttribute("appliedVoucherCode");

        if (voucherCode != null && !voucherCode.isBlank()) {
            Optional<Voucher> voucherOpt = voucherService.findByCode(voucherCode);
            if (voucherOpt.isPresent()) {
                Voucher v = voucherOpt.get();
                if (v.getMinOrderAmount() == null || totalAmount.compareTo(v.getMinOrderAmount()) >= 0) {
                    discountAmount = voucherService.calculateDiscount(v, totalAmount);
                } else {
                    voucherCode = null;
                }
            } else {
                voucherCode = null;
            }
        }

        try {
            orderService.createOrder(user, recipientName, phone, address, note, cart, discountAmount, voucherCode);
            cartService.clearCart(session);
            session.removeAttribute("appliedVoucherCode");
            redirectAttributes.addFlashAttribute("successMessage", "Đặt hàng thành công! Đơn hàng của bạn đã được chuyển tới các Nhà bán hàng.");
            return "redirect:/customer/orders";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/checkout";
        }
    }
}
