package com.travel.wallet.service;

import com.travel.wallet.model.Expense;
import com.travel.wallet.model.Money;
import com.travel.wallet.repository.ExpenseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ExpenseServiceTest {
    private ExpenseRepository repository;
    private ExchangeService exchangeService;
    private ExpenseService service;

    private final LocalDate date = LocalDate.of(2026,12,12);

    private final Money original = new Money(new BigDecimal("100"), "EUR");

    private final Money converted = new Money(new BigDecimal("1150"), "SEK");

    @BeforeEach
    void setUp() {
        repository = mock(ExpenseRepository.class);
        exchangeService = mock(ExchangeService.class);
        service = new ExpenseService(repository, exchangeService, "SEK");
    }

    @Test
    void shouldAddExpense() {
        when(exchangeService.convert(original, "SEK")).thenReturn(converted);

        Expense expense = service.addExpense("Dinner", original, date);

        assertNotNull(expense.id());
        assertEquals("Dinner", expense.description());
        assertSame(original, expense.originalAmount());
        assertSame(converted, expense.convertedAmount());
        assertEquals(date, expense.date());

        verify(exchangeService).convert(original, "SEK");
        verify(repository).save(expense);
    }

    @Test
    void shouldRejectInvalidDescription() {
        assertThrows(IllegalArgumentException.class, () -> service.addExpense(" ", original, date));
        verifyNoInteractions(exchangeService, repository);
    }

    @Test
    void shouldRejectInvalidAmount() {
        Money negative = new Money(new BigDecimal("-100"), "EUR");

        assertThrows(
                IllegalArgumentException.class, () -> service.addExpense("Dinner", negative, date)
        );
        verifyNoInteractions(exchangeService, repository);
    }

    @Test
    void shouldGetAllExpenses() {
        Expense expense = new Expense(
                UUID.randomUUID(),"Dinner", original, converted, date
        );

        when(repository.findAll()).thenReturn(List.of(expense));

        assertEquals(List.of(expense), service.getExpenses());
        verify(repository).findAll();
    }

    @Test
    void shouldDeleteExpense() {
        UUID id = UUID.randomUUID();

        when(repository.deleteById(id)).thenReturn(true);
        assertTrue(service.deleteExpense(id));
        verify(repository).deleteById(id);
    }

    @Test
    void shouldNotSaveWhenConversionFails() {
        IllegalStateException cause = new IllegalStateException("API unavailable");

        when(exchangeService.convert(original, "SEK")).thenThrow(cause);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> service.addExpense("Dinner", original, date)
        );

        assertSame(cause, exception);

        verifyNoInteractions(repository);
    }
}
