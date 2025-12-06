package com.busapp.backend.dto;

import java.math.BigDecimal;

public class TopUpRequest {
    private BigDecimal amount;
    private String paymentMethod;
    private String paymentGatewayTxnId;

    public TopUpRequest() {
    }

    public TopUpRequest(BigDecimal amount, String paymentMethod, String paymentGatewayTxnId) {
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentGatewayTxnId = paymentGatewayTxnId;
    }

    // Getters and Setters
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentGatewayTxnId() {
        return paymentGatewayTxnId;
    }

    public void setPaymentGatewayTxnId(String paymentGatewayTxnId) {
        this.paymentGatewayTxnId = paymentGatewayTxnId;
    }
}
