package com.travel.wallet.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class ExpenseTest {
    private final UUID id = UUID.randomUUID();

    private final LocalDate date = LocalDate.of(2026,12,12);

    private final Money original = new Money(new BigDecimal("100"), "EUR");

    private final Money converted = new Money(new BigDecimal("1150"), "SEK");

    @Test
    void shouldCreateExpense() {
        Expense expense = new Expense(id, "Dinner", original, converted, date);

        assertEquals(id, expense.id());
        assertEquals("Dinner", expense.description());
        assertSame(original, expense.originalAmount());
        assertSame(converted, expense.convertedAmount());
        assertEquals(date, expense.date());
    }

    @Test
    void shouldRejectInvalidAmount() {
        Money zero = new Money(new BigDecimal("0"), "EUR");

        Money negative = new Money(new BigDecimal("-100"), "EUR");

        assertThrows(IllegalArgumentException.class,
                () -> new Expense(id, "Dinner", zero, converted, date));
        assertThrows(IllegalArgumentException.class,
                () -> new Expense(id, "Dinner", negative, converted, date));
        assertThrows(IllegalArgumentException.class,
                () -> new Expense(id, "Dinner", new Money(BigDecimal.ZERO,"SEK"), converted, date));
    }

    @Test
    void shouldRejectBlankDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Expense(id, " ", original, converted, date));

        assertThrows(
                IllegalArgumentException.class,
                () -> new Expense(id, null, original, converted, date));
    }
}
