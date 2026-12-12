package com.travel.wallet.repository;

import com.travel.wallet.model.ExchangeRate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Currency;

public class InMemoryRateRepository implements RateRepository {

    private final Map<RateKey, ExchangeRate> rates = new HashMap<>();
    private final Map<RateKey, ExchangeRate> fetchedRates = new HashMap<>();

    @Override
    public void save(ExchangeRate exchangeRate) {
        if (exchangeRate == null) {
            throw new IllegalArgumentException();
        }

        RateKey key = new RateKey(
                exchangeRate.getFromCurrency(),
                exchangeRate.getToCurrency(),
                exchangeRate.getDate()
        );

        rates.put(key, exchangeRate);
    }

    @Override
    public Optional<ExchangeRate> find(String from, String to, LocalDate date) {
        validateQuery(from, to, date);
        RateKey key = new RateKey(from, to, date);
        return Optional.ofNullable(rates.get(key));
    }

    @Override
    public void saveFetchedOn(ExchangeRate exchangeRate, LocalDate fetchDate) {
        if (exchangeRate == null) {
            throw new IllegalArgumentException();
        }
        if (fetchDate == null) {
            throw new IllegalArgumentException();
        }
        save(exchangeRate);

        RateKey key = new RateKey(exchangeRate.getFromCurrency(), exchangeRate.getToCurrency(), fetchDate);
        fetchedRates.put(key, exchangeRate);
    }

    @Override
    public Optional<ExchangeRate> findFetchedOn(String from, String to, LocalDate fetchDate) {
        validateQuery(from, to, fetchDate);
        RateKey key = new RateKey(from, to, fetchDate);
        return Optional.ofNullable(fetchedRates.get(key));
    }

    private record RateKey(
            String from,
            String to,
            LocalDate date
    ) {}

    private void validateQuery(String from, String to, LocalDate fetchDate) {
        if (from == null || to == null) {
            throw new IllegalArgumentException();
        }
        Currency.getInstance(from);
        Currency.getInstance(to);
        if (fetchDate == null) {
            throw new IllegalArgumentException();
        }
    }
}
