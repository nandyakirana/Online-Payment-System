package com.dansmultipro.ops.repository;

import com.dansmultipro.ops.model.PaymentGateway;
import com.dansmultipro.ops.model.PaymentGatewayUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentGatewayUserRepository extends JpaRepository<PaymentGatewayUser, UUID> {
    boolean existsByGateway(PaymentGateway gateway);
}
