package com.mycompany.tmdd_java.repository;

import com.mycompany.tmdd_java.entity.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    Optional<Voucher> findByCodeIgnoreCaseAndActiveTrue(String code);
    List<Voucher> findByActiveTrue();
}
