package com.busapp.backend.dto;

import java.math.BigDecimal;

public class WalletResponse {
    private Long id;
    private BigDecimal balance;
    private String currency;
    private String status;
    private Long userId;

    public WalletResponse() {
    }

    public WalletResponse(Long id, BigDecimal balance, String currency, String status, Long userId) {
        this.id = id;
        this.balance = balance;
        this.currency = currency;
        this.status = status;
        this.userId = userId;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
