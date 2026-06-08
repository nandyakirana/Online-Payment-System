package com.dansmultipro.ops.repository;

import com.dansmultipro.ops.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PaymentStatusRepository extends JpaRepository<PaymentStatus, UUID> {
    Optional<PaymentStatus> findByStatus(String status);
}
