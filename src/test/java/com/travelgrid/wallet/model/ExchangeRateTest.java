package com.travelgrid.wallet.model;

import com.travel.wallet.model.ExchangeRate;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExchangeRateTest {

    @Test
    void shouldCreateExchangeRate() {
        String from = "EUR";
        String to = "SEK";
        BigDecimal rate = new BigDecimal("11.50");
        LocalDate date = LocalDate.of(2026, 12, 9);

        ExchangeRate exchangeRate = new ExchangeRate(from, to, rate, date);

        assertEquals(from, exchangeRate.getFromCurrency());
        assertEquals(to, exchangeRate.getToCurrency());
        assertEquals(rate, exchangeRate.getRate());
        assertEquals(date, exchangeRate.getDate());
    }

    @Test
    void shouldRejectNullFromCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(null, "SEK", new BigDecimal("11.50"), LocalDate.of(2026, 12, 9))
        );
    }

    @Test
    void shouldRejectInvalidFromCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                            "ABC",
                              "SEK",
                                        new BigDecimal("11.50"),
                                        LocalDate.of(2026, 12, 9))
        );
    }

    @Test
    void shouldRejectNullToCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                            "EUR",
                              null,
                                        new BigDecimal("11.50"),
                                        LocalDate.of(2026, 12, 9))
        );
    }

    @Test
    void shouldRejectInvalidToCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                            "EUR",
                              "ABC",
                                        new BigDecimal("11.50"),
                                        LocalDate.of(2026, 12, 9)
                )
        );
    }

    @Test
    void shouldRejectNullRate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                            "EUR",
                              "SEK",
                                   null,
                                        LocalDate.of(2026, 12, 9)
                )
        );
    }

    @Test
    void shouldRejectZeroRate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                                        "EUR",
                                        "SEK",
                                        new BigDecimal("0"),
                                        LocalDate.of(2026, 12, 9)
                )
        );
    }

    @Test
    void shouldRejectNegativeRate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                            "EUR",
                              "SEK",
                                        new BigDecimal("-1"),
                                        LocalDate.of(2026, 12, 9)
                )
        );
    }

    @Test
    void shouldRejectNullDate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ExchangeRate(
                            "EUR",
                              "SEK",
                                        new BigDecimal("-1"),
                                   null
                )
        );
    }
}
