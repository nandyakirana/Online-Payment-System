package com.dansmultipro.ops.repository;

import com.dansmultipro.ops.model.History;
import com.dansmultipro.ops.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface HistoryRepository extends JpaRepository<History, UUID> {
    Page<History> findByPayment_Customer(User customer, Pageable pageable);

    @Query("""
    SELECT h
    FROM History h
    INNER JOIN PaymentGatewayUser pgu ON pgu.paymentGateway = h.payment.paymentGateway
    WHERE pgu.admin.id = :id
    """)
    Page<History> findByPaymentGatewayUser(@Param("id") UUID id, Pageable pageable);

}
