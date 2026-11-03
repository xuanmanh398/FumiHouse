package com.mycompany.tmdd_java.service.impl;

import com.mycompany.tmdd_java.entity.DiscountType;
import com.mycompany.tmdd_java.entity.Voucher;
import com.mycompany.tmdd_java.repository.VoucherRepository;
import com.mycompany.tmdd_java.service.VoucherService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;

    public VoucherServiceImpl(VoucherRepository voucherRepository) {
        this.voucherRepository = voucherRepository;
    }

    @Override
    public List<Voucher> getActiveVouchers() {
        return voucherRepository.findByActiveTrue();
    }

    @Override
    public Optional<Voucher> findByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return Optional.empty();
        }
        return voucherRepository.findByCodeIgnoreCaseAndActiveTrue(code.trim());
    }

    @Override
    public BigDecimal calculateDiscount(Voucher voucher, BigDecimal orderTotalAmount) {
        if (voucher == null || orderTotalAmount == null || orderTotalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (voucher.getMinOrderAmount() != null && orderTotalAmount.compareTo(voucher.getMinOrderAmount()) < 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount = BigDecimal.ZERO;

        if (voucher.getDiscountType() == DiscountType.FIXED) {
            discount = voucher.getDiscountValue();
        } else if (voucher.getDiscountType() == DiscountType.PERCENTAGE) {
            discount = orderTotalAmount.multiply(voucher.getDiscountValue())
                    .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);

            if (voucher.getMaxDiscountAmount() != null && voucher.getMaxDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
                if (discount.compareTo(voucher.getMaxDiscountAmount()) > 0) {
                    discount = voucher.getMaxDiscountAmount();
                }
            }
        }

        if (discount.compareTo(orderTotalAmount) > 0) {
            discount = orderTotalAmount;
        }

        return discount;
    }

    @Override
    public Voucher saveVoucher(Voucher voucher) {
        return voucherRepository.save(voucher);
    }
}
