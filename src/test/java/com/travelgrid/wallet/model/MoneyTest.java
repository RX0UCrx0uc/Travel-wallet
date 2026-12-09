package com.travelgrid.wallet.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import com.travel.wallet.model.Money;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MoneyTest {
    @Test
    void shouldCreateMoney() {
        BigDecimal amount = new BigDecimal("100.00");
        String currency = "EUR";

        Money money = new Money(amount, currency);

        assertEquals(amount, money.getAmount());
        assertEquals(currency, money.getCurrency());
    }

    @Test
    void shouldRejectNullAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Money(null, "EUR")
        );
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Money(new BigDecimal("100"), null)
        );
    }

    @Test
    void shouldRejectEmptyCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Money(new BigDecimal("100"), "")
        );
    }

    @Test
    void shouldRejectInvalidCurrency() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Money(new BigDecimal("100"), "ABC")
        );
    }
}
