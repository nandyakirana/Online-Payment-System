package com.dansmultipro.ops.pojo;

import java.math.BigDecimal;

public class MailPojo {
    private String email;
    private String transactionNumber;
    private BigDecimal amount;
    private String accountNumber;
    private String status;

    private String customerName;
    private String productName;
    private String gatewayName;

    public MailPojo() {
    }

    public MailPojo(String email, String transactionNumber, BigDecimal amount, String accountNumber, String status, String customerName, String productName, String gatewayName) {
        this.email = email;
        this.transactionNumber = transactionNumber;
        this.amount = amount;
        this.accountNumber = accountNumber;
        this.status = status;
        this.customerName = customerName;
        this.productName = productName;
        this.gatewayName = gatewayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTransactionNumber() {
        return transactionNumber;
    }

    public void setTransactionNumber(String transactionNumber) {
        this.transactionNumber = transactionNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getGatewayName() {
        return gatewayName;
    }

    public void setGatewayName(String gatewayName) {
        this.gatewayName = gatewayName;
    }
}
