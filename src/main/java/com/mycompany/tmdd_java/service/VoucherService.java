package com.mycompany.tmdd_java.service;

import com.mycompany.tmdd_java.entity.Voucher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface VoucherService {
    List<Voucher> getActiveVouchers();
    Optional<Voucher> findByCode(String code);
    BigDecimal calculateDiscount(Voucher voucher, BigDecimal orderTotalAmount);
    Voucher saveVoucher(Voucher voucher);
}
