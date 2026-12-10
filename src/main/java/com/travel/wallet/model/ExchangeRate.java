package com.travel.wallet.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExchangeRate {

    public ExchangeRate(String fromCurrency,
                        String toCurrency,
                        BigDecimal rate,
                        LocalDate date) {
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rate = rate;
        this.date = date;
    }

    String fromCurrency;
    String toCurrency;
    BigDecimal rate;
    LocalDate date;

    public String getFromCurrency() {return this.fromCurrency;}
    public String getToCurrency() {return this.toCurrency;}
    public BigDecimal getRate() {return this.rate;}
    public LocalDate getDate() {return this.date;}
}
