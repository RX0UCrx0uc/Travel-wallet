package com.travel.wallet.repository;

import com.travel.wallet.model.Expense;
import com.travel.wallet.model.Money;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryExpenseRepositoryTest {
    private ExpenseRepository repository;
    private Expense expense;

    @BeforeEach
    void setUp() {
        repository = new InMemoryExpenseRepository();

        expense = new Expense(
                UUID.randomUUID(),
                "Dinner",
                new Money(new BigDecimal("100"), "EUR"),
                new Money(new BigDecimal("1150"), "SEK"),
                LocalDate.of(2026,12,12)
        );
    }

    @Test
    void shouldSaveAndFindExpense() {
        assertTrue(repository.findAll().isEmpty());

        repository.save(expense);

        assertEquals(List.of(expense), repository.findAll());
    }

    @Test
    void shouldDeleteExpense() {
        repository.save(expense);
        assertTrue(repository.deleteById(expense.id()));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldReturnFalseWhenExpenseDoesNotFound() {
        assertFalse(repository.deleteById(expense.id()));
    }
}
