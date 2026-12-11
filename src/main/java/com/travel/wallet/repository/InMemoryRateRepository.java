package com.travel.wallet.repository;

import com.travel.wallet.model.ExchangeRate;

import java.time.LocalDate;
import java.util.Optional;

public class InMemoryRateRepository implements RateRepository {
    @Override
    public void save(ExchangeRate rate) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Optional<ExchangeRate> find(
            String from, String to, LocalDate date
    ) {
        throw new UnsupportedOperationException();
    }
}
