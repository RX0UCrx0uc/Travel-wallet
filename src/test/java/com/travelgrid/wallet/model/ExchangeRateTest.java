package com.travelgrid.wallet.model;

import com.travel.wallet.model.ExchangeRate;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
