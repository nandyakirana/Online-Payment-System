package com.dansmultipro.ops.repository;

import com.dansmultipro.ops.model.PaymentGateway;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PaymentGatewayRepository extends JpaRepository<PaymentGateway, UUID> {
    boolean existsByCode(String code);

}
