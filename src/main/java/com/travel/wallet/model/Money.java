package com.travel.wallet.model;

import java.math.BigDecimal;

public class Money {
    private final BigDecimal amount;
    private final String currency;
    public Money(BigDecimal amount, String currency) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }
        this.amount = amount;
        this.currency = currency;
    }

    public BigDecimal getAmount() {return amount;}
    public String getCurrency() { return currency;}
}
