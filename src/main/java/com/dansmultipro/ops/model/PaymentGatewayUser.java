package com.dansmultipro.ops.model;

import jakarta.persistence.*;

@Entity
@Table(name = "payment_gateway_users",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "payment_gateway_id"}))
public class PaymentGatewayUser extends BaseModel{
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User admin;

    @OneToOne
    @JoinColumn(name = "payment_gateway_id", nullable = false)
    private PaymentGateway paymentGateway;

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

    public PaymentGateway getPaymentGateway() {
        return paymentGateway;
    }

    public void setPaymentGateway(PaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }
}
