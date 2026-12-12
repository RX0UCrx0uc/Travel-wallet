package com.travel.wallet.repository;

import com.travel.wallet.model.ExchangeRate;

import java.time.LocalDate;
import java.util.Optional;

public interface RateRepository {
    void save(ExchangeRate exchangeRate);

    Optional<ExchangeRate> find(String from, String to, LocalDate date);

    void saveFetchedOn(ExchangeRate exchangeRate, LocalDate fetchDate);

    Optional<ExchangeRate> findFetchedOn(String from, String to, LocalDate date);
}
