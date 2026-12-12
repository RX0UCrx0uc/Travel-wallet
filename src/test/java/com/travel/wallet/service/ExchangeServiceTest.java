package com.travel.wallet.service;

import com.travel.wallet.model.ExchangeRate;
import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;
import com.travel.wallet.repository.InMemoryRateRepository;
import com.travel.wallet.repository.RateRepository;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExchangeServiceTest {

    private Clock fixedClock() {
        return Clock.fixed(
                Instant.parse("2026-12-12T12:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldConvertEuroToSek() {
        RateProvider provider = (from, to) ->
                new ExchangeRate(
                        from, to,
                        new BigDecimal("11.50"),
                        LocalDate.of(2026, 12, 11)
                );

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        ExchangeService service = new ExchangeService(provider);

        Money result = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), result.getAmount());
        assertEquals("SEK", result.getCurrency());
    }

    @Test
    void shouldRequestCorrectExchangeRate() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK")).thenReturn(
                new ExchangeRate(
                        "EUR", "SEK",
                        new BigDecimal("11.50"),
                        LocalDate.of(2026, 12, 11)
                )
        );

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        Money result = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), result.getAmount());
        assertEquals("SEK", result.getCurrency());

        verify(provider, times(1)).getRate("EUR", "SEK");
    }

    @Test
    void shouldNotRequestRateForSameCurrency() {
        RateProvider provider = mock(RateProvider.class);

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        Money result = service.convert(money, "EUR");

        assertSame(money, result);
        assertEquals("EUR", result.getCurrency());

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectNullProvider() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeService(null)
        );
    }

    @Test
    void shouldRejectNullMoney() {
        RateProvider provider = mock(RateProvider.class);

        ExchangeService service = new ExchangeService(provider);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.convert(null, "SEK")
        );

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectNullTargetCurrency() {
        RateProvider provider = mock(RateProvider.class);

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.convert(money, null)
        );

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectInvalidTargetCurrency() {
        RateProvider provider = mock(RateProvider.class);

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.convert(money, "ABC")
        );

        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectInvalidExchangeRate() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK"))
                .thenReturn(null);

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.convert(money, "SEK")
        );
    }

    @Test
    void shouldHandleProviderException() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK"))
                .thenThrow(new RuntimeException("API unavailable"));

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> service.convert(money, "SEK")
        );

        assertEquals("API unavailable", exception.getMessage());

        verify(provider, times(1)).getRate("EUR", "SEK");
    }

    @Test
    void shouldRejectMismatchedFromCurrency() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK")).thenReturn(
                new ExchangeRate(
                        "USD", "SEK",
                        new BigDecimal("11.50"),
                        LocalDate.of(2026, 12, 11)
                )
        );

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.convert(money, "SEK")
        );
    }

    @Test
    void shouldRejectMismatchedToCurrency() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK")).thenReturn(
                new ExchangeRate(
                        "EUR", "USD",
                        new BigDecimal("11.50"),
                        LocalDate.of(2026, 12, 11)
                )
        );

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.convert(money, "SEK")
        );
    }

    @Test
    void shouldUseCachedRateWithoutCallingProvider() {
        RateProvider provider = mock(RateProvider.class);
        RateRepository repository = new InMemoryRateRepository();
        Clock clock = fixedClock();

        ExchangeRate rate = new ExchangeRate(
                "EUR", "SEK",
                new BigDecimal("11.50"),
                LocalDate.of(2026, 12, 11)
        );

        repository.saveFetchedOn(rate, LocalDate.now(clock));

        ExchangeService service =
                new ExchangeService(provider, repository, clock);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        Money result = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), result.getAmount());
        assertEquals("SEK", result.getCurrency());

        verifyNoInteractions(provider);
    }

    @Test
    void shouldFetchAndCacheRateOnlyOnce() {
        RateProvider provider = mock(RateProvider.class);
        RateRepository repository = new InMemoryRateRepository();
        Clock clock = fixedClock();

        ExchangeRate rate = new ExchangeRate(
                "EUR", "SEK",
                new BigDecimal("11.50"),
                LocalDate.of(2026, 12, 11)
        );

        when(provider.getRate("EUR", "SEK"))
                .thenReturn(rate);

        ExchangeService service =
                new ExchangeService(provider, repository, clock);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        Money first = service.convert(money, "SEK");
        Money second = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), first.getAmount());
        assertEquals(first.getAmount(), second.getAmount());

        verify(provider, times(1)).getRate("EUR", "SEK");

        assertSame(
                rate,
                repository.findFetchedOn(
                        "EUR", "SEK", LocalDate.now(clock)
                ).orElseThrow()
        );
    }

    @Test
    void shouldRefreshRateOnNextDay() {
        RateProvider provider = mock(RateProvider.class);
        RateRepository repository = new InMemoryRateRepository();

        Clock day1 = fixedClock();

        Clock day2 = Clock.fixed(
                Instant.parse("2026-12-13T12:00:00Z"),
                ZoneOffset.UTC
        );

        ExchangeRate rate1 = new ExchangeRate(
                "EUR", "SEK",
                new BigDecimal("11.50"),
                LocalDate.of(2026, 12, 11)
        );

        ExchangeRate rate2 = new ExchangeRate(
                "EUR", "SEK",
                new BigDecimal("11.50"),
                LocalDate.of(2026, 12, 11)
        );

        when(provider.getRate("EUR", "SEK"))
                .thenReturn(rate1, rate2);

        ExchangeService service1 =
                new ExchangeService(provider, repository, day1);

        ExchangeService service2 =
                new ExchangeService(provider, repository, day2);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        Money first = service1.convert(money, "SEK");
        Money second = service2.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), first.getAmount());
        assertEquals(new BigDecimal("1150.00"), second.getAmount());

        verify(provider, times(2)).getRate("EUR", "SEK");

        assertSame(
                rate1,
                repository.findFetchedOn(
                        "EUR", "SEK", LocalDate.now(day1)
                ).orElseThrow()
        );

        assertSame(
                rate2,
                repository.findFetchedOn(
                        "EUR", "SEK", LocalDate.now(day2)
                ).orElseThrow()
        );
    }

    @Test
    void shouldNotCacheMismatchedRate() {
        RateProvider provider = mock(RateProvider.class);
        RateRepository repository = new InMemoryRateRepository();
        Clock clock = fixedClock();

        ExchangeRate wrongRate = new ExchangeRate(
                "USD", "SEK",
                new BigDecimal("11.50"),
                LocalDate.of(2026, 12, 11)
        );

        when(provider.getRate("EUR", "SEK"))
                .thenReturn(wrongRate);

        ExchangeService service =
                new ExchangeService(provider, repository, clock);

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        assertThrows(
                IllegalStateException.class,
                () -> service.convert(money, "SEK")
        );

        assertTrue(
                repository.findFetchedOn(
                        "EUR", "SEK", LocalDate.now(clock)
                ).isEmpty()
        );

        assertTrue(
                repository.findFetchedOn(
                        "USD", "SEK", LocalDate.now(clock)
                ).isEmpty()
        );

        assertTrue(
                repository.find(
                        "USD", "SEK", wrongRate.getDate()
                ).isEmpty()
        );

        verify(provider, times(1)).getRate("EUR", "SEK");
    }

    @Test
    void shouldRejectNullRepository() {
        RateProvider provider = mock(RateProvider.class);

        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeService(
                        provider, null, fixedClock()
                )
        );
    }

    @Test
    void shouldRejectNullClock() {
        RateProvider provider = mock(RateProvider.class);
        RateRepository repository = new InMemoryRateRepository();

        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeService(
                        provider, repository, null
                )
        );
    }

    @Test
    void shouldSkipRepositoryForSameCurrency() {
        RateProvider provider = mock(RateProvider.class);
        RateRepository repository = mock(RateRepository.class);

        ExchangeService service =
                new ExchangeService(provider, repository, fixedClock());

        Money money = new Money(
                new BigDecimal("100"), "EUR"
        );

        Money result = service.convert(money, "EUR");

        assertSame(money, result);

        verifyNoInteractions(provider, repository);
    }
}