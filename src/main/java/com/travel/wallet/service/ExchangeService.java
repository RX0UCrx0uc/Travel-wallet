package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;

import java.math.BigDecimal;

public class ExchangeService {
    private final RateProvider provider;

    public ExchangeService(RateProvider provider) {
        this.provider = provider;
    }

    public Money convert(Money money, String targetCurrency) {
        if (money.getCurrency().equals(targetCurrency)) {
            return money;
        }
        BigDecimal rate = provider.getRate(money.getCurrency(), targetCurrency);
        BigDecimal result = money.getAmount().multiply(rate);
        return new Money(result, targetCurrency);
    }


}
