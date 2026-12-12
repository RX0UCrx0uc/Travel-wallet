package com.travel.wallet.repository;

import com.travel.wallet.model.ExchangeRate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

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

    @Test
    void shouldUpdateExistingExchangeRate() {
        ExchangeRate oldRate = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);
        ExchangeRate newRate = new ExchangeRate("EUR","SEK", new BigDecimal("11.60"), date);

        repository.save(oldRate);
        repository.save(newRate);

        assertSame(newRate, repository.find("EUR", "SEK", date).orElseThrow());
    }

    @Test
    void shouldRejectNullExchangeRate() {
        assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(IllegalArgumentException.class, () -> repository.find("EUR", "SEK", null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ABC", "eur"})
    void shouldRejectInvalidCurrency(String currency) {
        assertThrows(IllegalArgumentException.class, () -> repository.find(currency, "SEK", date));
        assertThrows(IllegalArgumentException.class, () -> repository.find("EUR", currency, date));
    }

    @Test
    void shouldStoreRateByFetchDate() {
        ExchangeRate rate = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);
        LocalDate fetchDate = date.plusDays(1);
        repository.saveFetchedOn(rate, fetchDate);

        assertSame(rate, repository.findFetchedOn("EUR", "SEK", fetchDate).orElseThrow());
        assertSame(rate, repository.find("EUR", "SEK", date).orElseThrow());
        assertTrue(repository.find("EUR", "SEK", fetchDate).isEmpty());
    }

    @Test
    void shouldReturnEmptyForDifferentFetchDate() {
        ExchangeRate rate = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);
        repository.saveFetchedOn(rate, date);

        assertTrue(repository.findFetchedOn("EUR", "SEK", date.plusDays(1)).isEmpty());
    }

    @Test
    void shouldRejectNullFetchDate() {
        ExchangeRate rate = new ExchangeRate("EUR","SEK", new BigDecimal("11.50"), date);

        assertThrows(IllegalArgumentException.class, () -> repository.saveFetchedOn(rate, null));
        assertThrows(IllegalArgumentException.class, () -> repository.findFetchedOn("EUR", "SEK", null));
    }

    @Test
    void shouldRejectNullFetchedRate() {
        assertThrows(IllegalArgumentException.class, () -> repository.saveFetchedOn(null, date));
    }
}
