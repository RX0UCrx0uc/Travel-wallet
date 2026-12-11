package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;
import com.travel.wallet.model.ExchangeRate;

import java.math.BigDecimal;
import java.util.Currency;

public class ExchangeService {
    private final RateProvider provider;

    public ExchangeService(RateProvider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("provider cannot be null");
        }
        this.provider = provider;
    }

    public Money convert(Money money, String targetCurrency) {
        if (money == null) {
            throw new IllegalArgumentException("money cannot be null");
        }
        if (targetCurrency == null) {
            throw new IllegalArgumentException("targetCurrency cannot be null");
        }
        Currency currency = Currency.getInstance(targetCurrency);
        if (money.getCurrency().equals(targetCurrency)) {
            return money;
        }
        ExchangeRate exchangeRate = provider.getRate(money.getCurrency(), targetCurrency);
        if (exchangeRate == null
                || !exchangeRate.getFromCurrency().equals(money.getCurrency())
                || !exchangeRate.getToCurrency().equals(targetCurrency))
        { throw new IllegalArgumentException("Invalid exchange rate "); }
        BigDecimal result = money.getAmount().multiply(exchangeRate.getRate());
        return new Money(result, targetCurrency);
    }


}
