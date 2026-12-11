package com.travel.wallet.repository;

import com.travel.wallet.model.ExchangeRate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryRateRepository implements RateRepository {

    private final Map<RateKey, ExchangeRate> rates = new HashMap<>();

    @Override
    public void save(ExchangeRate exchangeRate) {
        RateKey key = new RateKey(
                exchangeRate.getFromCurrency(),
                exchangeRate.getToCurrency(),
                exchangeRate.getDate()
        );

        rates.put(key, exchangeRate);
    }

    @Override
    public Optional<ExchangeRate> find(String from, String to, LocalDate date) {
        RateKey key = new RateKey(from, to, date);
        return Optional.ofNullable(rates.get(key));
    }

    private record RateKey(
            String from,
            String to,
            LocalDate date
    ) {}
}
