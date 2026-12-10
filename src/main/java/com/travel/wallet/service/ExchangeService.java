package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;

public class ExchangeService {
    private final RateProvider provider;

    public ExchangeService(RateProvider provider) {
        this.provider = provider;
    }

    public Money convert(Money money, String targetCurrency) {
        throw new UnsupportedOperationException();
    }
}
