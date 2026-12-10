package com.travel.wallet.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

public class ExchangeRate {

    public ExchangeRate(String fromCurrency,
                        String toCurrency,
                        BigDecimal rate,
                        LocalDate date) {

        Currency.getInstance(fromCurrency);
        if (fromCurrency == null) {
            throw new IllegalArgumentException("Invalid currency");
        }
        this.fromCurrency = fromCurrency;

        Currency.getInstance(toCurrency);
        if (toCurrency == null) {
            throw new IllegalArgumentException("Invalid currency");
        }
        this.toCurrency = toCurrency;

        if (this.rate == null || this.rate.signum() <= 0) {
            throw new IllegalArgumentException("Invalid rate");
        }
        this.rate = rate;

        if (this.date == null) {
            throw new IllegalArgumentException("Invalid date");
        }
        this.date = date;
    }

    String fromCurrency;
    String toCurrency;
    BigDecimal rate;
    LocalDate date;

    public String getFromCurrency() {
        return this.fromCurrency;
    }
    public String getToCurrency() {
        return this.toCurrency;
    }
    public BigDecimal getRate() {
        return this.rate;
    }
    public LocalDate getDate() {
        return this.date;
    }
}
