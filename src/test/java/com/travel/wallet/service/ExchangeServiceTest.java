package com.travel.wallet.service;

import com.travel.wallet.model.ExchangeRate;
import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ExchangeServiceTest {

    @Test
    void shouldConvertEuroToSek() {
        RateProvider provider = (from, to) ->
                new ExchangeRate(from, to, new BigDecimal("11.50"), LocalDate.of(2026,12,11));
        Money money = new Money(new BigDecimal("100"), "EUR");
        ExchangeService service = new ExchangeService(provider);

        Money result = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), result.getAmount());
        assertEquals("SEK", result.getCurrency());
    }

    @Test
    void shouldRequestCorrectExchangeRate() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK")).thenReturn(
                new ExchangeRate("EUR", "SEK", new BigDecimal("11.50"), LocalDate.of(2026,12,11))
                );
        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        Money result = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), result.getAmount());
        assertEquals("SEK", result.getCurrency());
        verify(provider, times(1)).getRate("EUR", "SEK");
    }

    @Test
    void shouldNotRequestRateForSameCurrency() {
        RateProvider provider = mock(RateProvider.class);

        ExchangeService service = new ExchangeService(provider);

        Money money = new Money(new BigDecimal("100"), "EUR");

        Money result = service.convert(money, "EUR");

        assertEquals(new BigDecimal("100"), result.getAmount());
        assertEquals("EUR", result.getCurrency());
        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectNullProvider() {
        assertThrows(IllegalArgumentException.class, () -> new ExchangeService(null));
    }

    @Test
    void shouldRejectNullMoney() {
        RateProvider provider = mock(RateProvider.class);
        ExchangeService service = new ExchangeService(provider);
        assertThrows(IllegalArgumentException.class, () -> service.convert(null, "SEK"));
        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectNullTargetCurrency() {
        RateProvider provider = mock(RateProvider.class);
        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        assertThrows(IllegalArgumentException.class, () -> service.convert(money, null));
        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectInvalidTargetCurrency() {
        RateProvider provider = mock(RateProvider.class);
        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        assertThrows(IllegalArgumentException.class, () -> service.convert(money, "ABC"));
        verifyNoInteractions(provider);
    }

    @Test
    void shouldRejectInvalidExchangeRate() {
        RateProvider provider = mock(RateProvider.class);
        when(provider.getRate("EUR", "SEK")).thenReturn(null);

        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        assertThrows(IllegalArgumentException.class, () -> service.convert(money, "SEK"));
    }

    @Test
    void shouldHandleProviderException() {
        RateProvider provider = mock(RateProvider.class);
        when(provider.getRate("EUR", "SEK")).thenThrow(new RuntimeException("API unavailable"));

        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.convert(money, "SEK"));
        assertEquals("API unavailable", exception.getMessage());
        verify(provider, times(1)).getRate("EUR", "SEK");
    }

    @Test
    void shouldRejectMismacthedFromCurrency() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK")).thenReturn(
                new ExchangeRate (
                        "USD",
                        "SEK",
                        new BigDecimal("11.50"),
                        LocalDate.of(2026,12,11)
                )
        );

        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        assertThrows(IllegalArgumentException.class, () -> service.convert(money, "SEK"));
    }

    @Test
    void shouldRejectMismacthedToCurrency() {
        RateProvider provider = mock(RateProvider.class);

        when(provider.getRate("EUR", "SEK")).thenReturn(
                new ExchangeRate (
                        "EUR",
                        "USD",
                        new BigDecimal("11.50"),
                        LocalDate.of(2026,12,11)
                )
        );

        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        assertThrows(IllegalArgumentException.class, () -> service.convert(money, "SEK"));
    }
}
