package com.travel.wallet.service;

import com.travel.wallet.model.Expense;
import com.travel.wallet.model.Money;
import com.travel.wallet.repository.ExpenseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ReportServiceTest {
    private ExpenseRepository repository;
    private ReportService service;

    @BeforeEach
    void setUp() {
        repository = mock(ExpenseRepository.class);
        service = new ReportService(repository, "SEK");
    }

    private Expense createExpense(String description, String amount) {
        Money money = new Money(new BigDecimal(amount), "SEK");

        return new Expense(UUID.randomUUID(), description, money, money, LocalDate.of(2026,12,12));
    }

    @Test
    void shouldReturnZeroExpenses() {
        when(repository.findAll()).thenReturn(List.of());

        Money result = service.getTotalExpenses();

        assertEquals(BigDecimal.ZERO, result.getAmount());
        assertEquals("SEK", result.getCurrency());
    }

    @Test
    void shouldCalculateTotalExpense() {
        Expense first = new Expense(
                UUID.randomUUID(),
                "Dinner",
                new Money(new BigDecimal("100"), "EUR"),
                new Money(new BigDecimal("1150"), "SEK"),
                LocalDate.of(2026,12,12)
        );
        Expense second = createExpense("Hotel", "850");

        when(repository.findAll()).thenReturn(List.of(first, second));

        Money result = service.getTotalExpenses();
        assertEquals(new BigDecimal("1150"), result.getAmount());
        assertEquals("SEK", result.getCurrency());
        verify(repository).findAll();
    }

    @Test
    void shouldCalculateRemainBudget() {
        when(repository.findAll()).thenReturn(List.of(createExpense("Hotel", "2000")));

        Money budget = new Money(new BigDecimal("5000"), "SEK");
        Money result = service.getRemainingBudget(budget);

        assertEquals(new BigDecimal("3000"), result.getAmount());
        assertEquals("SEK", result.getCurrency());
    }

    @Test
    void shouldAllowNegativeRemainBudget() {
        when(repository.findAll()).thenReturn(List.of(createExpense("Hotel", "6000")));

        Money budget = new Money(new BigDecimal("5000"), "SEK");

        Money result = service.getRemainingBudget(budget);

        assertEquals(new BigDecimal("-1000"), result.getAmount());
    }

    @Test
    void shouldRejectDifferentBudgetCurrency() {
        Money budget = new Money(new BigDecimal("5000"), "EUR");

        assertThrows(IllegalArgumentException.class, () -> service.getRemainingBudget(budget));

        verifyNoInteractions(repository);
    }
}
