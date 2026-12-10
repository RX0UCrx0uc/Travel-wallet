package com.travel.wallet.model;

import jdk.jshell.spi.ExecutionControl;

import java.math.BigDecimal;
import java.util.Currency;

public class Money {
    private final BigDecimal amount;
    private final String currency;

    public Money(BigDecimal amount, String currency) {
        if (amount == null) {
            throw new IllegalArgumentException("Amount cannot be null");
        }

        if(currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }

        Currency.getInstance(currency);

        this.amount = amount;
        this.currency = currency;
    }

    public BigDecimal getAmount() {return amount;}
    public String getCurrency() { return currency;}

    public Money add(Money money) {
        validateSameCurrency(money);
        BigDecimal result = this.amount.add(money.amount);
        return new Money(result, this.currency);
    }

    public Money subtract(Money money) {
        validateSameCurrency(money);
        BigDecimal result = this.amount.subtract(money.amount);
        return new Money(result, this.currency);
    }

    public Money multiply(BigDecimal multiplier) {
        if (multiplier == null) {
            throw new IllegalArgumentException("Multiplier cannot be null");
        }
        return new Money(this.amount.multiply(multiplier), this.currency);
    }

    public void validateSameCurrency(Money money) {
        if (money == null) {
            throw new IllegalArgumentException("Money cannot be null");
        }
        if (!this.currency.equals(money.currency)) {
            throw new IllegalArgumentException("Currency does not match");
        }
    }
}
