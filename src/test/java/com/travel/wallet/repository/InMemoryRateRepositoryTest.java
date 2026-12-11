package com.travel.wallet.repository;

import com.travel.wallet.model.ExchangeRate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRateRepositoryTest {
    private RateRepository repository;
    private final LocalDate date = LocalDate.of(2026, 12, 11);

    @BeforeEach
    void setUp() {
        repository = new InMemoryRateRepository();
    }

    @Test
    void shouldSaveAndFindExchangeRate() {
        ExchangeRate rate = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);

        repository.save(rate);

        Optional<ExchangeRate> result = repository.find("EUR", "SEK", date);

        assertTrue(result.isPresent());
        assertSame(rate, result.get());
    }

    @Test
    void shouldReturnEmptyWhenRateNotFound() {
        Optional<ExchangeRate> result = repository.find("EUR", "SEK", date);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldStoreRatesForDifferentDates() {
        ExchangeRate rate1 = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);

        ExchangeRate rate2 = new ExchangeRate("EUR","SEK", new BigDecimal("11.60"), date.plusDays(1));

        repository.save(rate1);
        repository.save(rate2);

        assertSame(rate1, repository.find("EUR", "SEK", date).orElseThrow());
        assertSame(rate2, repository.find("EUR", "SEK", date.plusDays(1)).orElseThrow());
    }

    @Test
    void shouldStoreDifferentCurrency() {
        ExchangeRate rate1 = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);
        ExchangeRate rate2 = new ExchangeRate("SEK","EUR", new BigDecimal("0.087"), date);
        repository.save(rate1);
        repository.save(rate2);
        assertSame(rate1, repository.find("EUR", "SEK", date).orElseThrow());
        assertSame(rate2, repository.find("SEK", "EUR", date).orElseThrow());
    }

}
