package com.travel.wallet.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

public class ExchangeRate {

    public ExchangeRate(String fromCurrency,
                        String toCurrency,
                        BigDecimal rate,
                        LocalDate date) {

        if (fromCurrency == null) {
            throw new IllegalArgumentException("Invalid currency");
        }
        Currency.getInstance(fromCurrency);
        this.fromCurrency = fromCurrency;

        if (toCurrency == null) {
            throw new IllegalArgumentException("Invalid currency");
        }
        Currency.getInstance(toCurrency);
        this.toCurrency = toCurrency;

        if (rate == null || rate.signum() <= 0) {
            throw new IllegalArgumentException("Invalid rate");
        }
        this.rate = rate;

        if (date == null) {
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
