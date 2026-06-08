package com.dansmultipro.ops.repository;

import com.dansmultipro.ops.model.Payment;
import com.dansmultipro.ops.model.Product;
import com.dansmultipro.ops.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    boolean existsByProduct(Product product);

    Page<Payment> findByCustomer(User customer, Pageable pageable);

    @Query("""
            SELECT p
            FROM Payment p
            INNER JOIN PaymentGatewayUser pgu ON pgu.paymentGateway.id = p.paymentGateway.id
            WHERE pgu.admin.id = :adminId
            """)

    Page<Payment> findByPaymentGateway(@Param("adminId") UUID adminId, Pageable pageable);
}
