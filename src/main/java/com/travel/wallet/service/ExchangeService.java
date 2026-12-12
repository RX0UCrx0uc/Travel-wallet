package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;
import com.travel.wallet.model.ExchangeRate;
import com.travel.wallet.repository.InMemoryRateRepository;
import com.travel.wallet.repository.RateRepository;
import com.travel.wallet.repository.InMemoryExpenseRepository;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;
import java.time.Clock;
import java.time.LocalDate;

public class ExchangeService {
    private final RateProvider provider;
    private final RateRepository repository;
    private final Clock clock;

    public ExchangeService(RateProvider provider) {
        this(provider, new InMemoryRateRepository(), Clock.systemDefaultZone());
    }

    public ExchangeService(RateProvider provider, RateRepository repository, Clock clock) {
        if (provider == null) {
            throw new IllegalArgumentException("provider cannot be null");
        }

        if (repository == null) {
            throw new IllegalArgumentException("repository cannot be null");
        }

        if (clock == null) {
            throw new IllegalArgumentException("clock cannot be null");
        }

        this.provider = provider;
        this.repository = repository;
        this.clock = clock;
    }

    public Money convert(Money money, String targetCurrency) {
        if (money == null) {
            throw new IllegalArgumentException("money cannot be null");
        }
        if (targetCurrency == null) {
            throw new IllegalArgumentException("targetCurrency cannot be null");
        }

        Currency.getInstance(targetCurrency);
        String from = money.getCurrency();

        if (from.equals(targetCurrency)) {
            return money;
        }

        LocalDate today = LocalDate.now(clock);

        Optional<ExchangeRate> cachedRate = repository.findFetchedOn(from, targetCurrency, today);

        ExchangeRate exchangeRate;
        if (cachedRate.isPresent()) {
            exchangeRate = cachedRate.get();
            validateExchangeRate(exchangeRate, from, targetCurrency);
        } else {
            exchangeRate = provider.getRate(from, targetCurrency);
            validateExchangeRate(exchangeRate, from, targetCurrency);

            repository.saveFetchedOn(exchangeRate,today);
        }

        BigDecimal result = money.getAmount().multiply(exchangeRate.getRate());
        return new Money(result, targetCurrency);
    }

    private void validateExchangeRate(ExchangeRate exchangeRate, String from, String targetCurrency) {
        if (exchangeRate == null
                || !exchangeRate.getFromCurrency().equals(from)
                || !exchangeRate.getToCurrency().equals(targetCurrency))
        { throw new IllegalStateException("Invalid exchange rate "); }
    }
}
