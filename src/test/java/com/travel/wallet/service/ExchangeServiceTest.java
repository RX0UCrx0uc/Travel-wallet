package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.infrastructure.RateProvider;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExchangeServiceTest {

    @Test
    void shouldConvertEuroToSek() {
        RateProvider provider = (from, to) -> new BigDecimal("11.50");
        Money money = new Money(new BigDecimal("100"), "EUR");
        ExchangeService service = new ExchangeService(provider);

        Money result = service.convert(money, "SEK");

        assertEquals(new BigDecimal("1150.00"), result.getAmount());
        assertEquals("SEK", result.getCurrency());
    }
}
