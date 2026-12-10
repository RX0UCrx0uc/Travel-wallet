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

    @Test
    void shouldAcceptZeroAmount() {
        Money money = new Money(BigDecimal.ZERO, "EUR");
        assertEquals(BigDecimal.ZERO, money.getAmount());
    }

    @Test
    void shouldAddMoneyWithSameCurrency() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        Money money2 = new Money(new BigDecimal("50"), "EUR");

        Money result = money1.add(money2);

        assertEquals(new BigDecimal("150"), result.getAmount());
        assertEquals("EUR", result.getCurrency());

        assertEquals(new BigDecimal("100"), money1.getAmount());
        assertEquals(new BigDecimal("50"), money2.getAmount());
    }

    @Test
    void shouldRejectAddingDifferentCurrencies() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        Money money2 = new Money(new BigDecimal("50"), "SEK");

        assertThrows(
                IllegalArgumentException.class,
                () -> money1.add(money2)
        );
    }

    @Test
    void shouldSubtractMoneyWithSameCurrency() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        Money money2 = new Money(new BigDecimal("30"), "EUR");

        Money result = money1.subtract(money2);

        assertEquals(new BigDecimal("70"), result.getAmount());
        assertEquals("EUR", result.getCurrency());

        assertEquals(new BigDecimal("100"), money1.getAmount());
        assertEquals(new BigDecimal("30"), money2.getAmount());
    }

    @Test
    void shouldSubtractToZero() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        Money money2 = new Money(new BigDecimal("100"), "EUR");

        Money result = money1.subtract(money2);
        assertEquals(new BigDecimal("0"), result.getAmount());
    }

    @Test
    void shouldAllowNegativeAmount() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        Money money2 = new Money(new BigDecimal("150"), "EUR");

        Money result = money1.subtract(money2);
        assertEquals(new BigDecimal("-50"), result.getAmount());
    }

    @Test
    void shouldRejectSubtractingDifferentCurrencies() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        Money money2 = new Money(new BigDecimal("50"), "SEK");

        assertThrows(
                IllegalArgumentException.class,
                () -> money1.subtract(money2)
        );
    }

    @Test
    void shouldMultiplyMoney() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");

        Money result = money1.multiply(new BigDecimal("2"));

        assertEquals(new BigDecimal("200"), result.getAmount());
        assertEquals("EUR", result.getCurrency());

        assertEquals(new BigDecimal("100"), money1.getAmount());
    }

    @Test
    void shouldMultiplyByZero() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");

        Money result = money1.multiply(BigDecimal.ZERO);

        assertEquals(new BigDecimal("0"), result.getAmount());
    }

    @Test
    void shouldMultiplyByDecimal() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");

        Money result = money1.multiply(new BigDecimal("0.5"));

        assertEquals(new BigDecimal("50.0"), result.getAmount());
    }

    @Test
    void shouldMultiplyByNegativeNumber() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");

        Money result = money1.multiply(new BigDecimal("-1"));

        assertEquals(new BigDecimal("-100"), result.getAmount());
    }

    @Test
    void shouldRejectAddingNull() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        assertThrows(
                IllegalArgumentException.class,
                () -> money1.add(null)
        );
    }

    @Test
    void shouldRejectSubtractingNull() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");
        assertThrows(
                IllegalArgumentException.class,
                () -> money1.subtract(null)
        );
    }

    @Test
    void shouldRejectNullMultiplyer() {
        Money money1 = new Money(new BigDecimal("100"), "EUR");

        assertThrows(
                IllegalArgumentException.class,
                () -> money1.multiply(null)
        );
    }

    @Test
    void shouldAddWithDecimalPrecision() {
        Money money1 = new Money(new BigDecimal("0.1"), "EUR");
        Money money2 = new Money(new BigDecimal("0.2"), "EUR");
        Money result = money1.add(money2);

        assertEquals(new BigDecimal("0.3"), result.getAmount());
    }

    @Test
    void shouldSubtractWithDecimalPrecision() {
        Money money1 = new Money(new BigDecimal("0.2"), "EUR");
        Money money2 = new Money(new BigDecimal("0.1"), "EUR");
        Money result = money1.subtract(money2);

        assertEquals(new BigDecimal("0.1"), result.getAmount());
    }

    @Test
    void shouldMultiplyWithDecimalPrecision() {
        Money money1 = new Money(new BigDecimal("0.2"), "EUR");
        Money result = money1.multiply(new BigDecimal("0.2"));

        assertEquals(new BigDecimal("0.04"), result.getAmount());
    }
}
