package com.travel.wallet.infrastructure;

import com.travel.wallet.model.ExchangeRate;

@FunctionalInterface
public interface RateProvider {
    ExchangeRate getRate(String from, String to);
}
