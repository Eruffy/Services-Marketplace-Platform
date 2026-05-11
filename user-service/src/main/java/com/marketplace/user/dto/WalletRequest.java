package com.marketplace.user.dto;

import java.math.BigDecimal;

public class WalletRequest {
    private BigDecimal amount;

    public WalletRequest() {}

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
