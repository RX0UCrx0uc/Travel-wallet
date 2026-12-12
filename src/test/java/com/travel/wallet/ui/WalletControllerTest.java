package com.travel.wallet.ui;

import com.travel.wallet.model.Money;
import com.travel.wallet.model.Expense;
import com.travel.wallet.service.ExpenseService;
import com.travel.wallet.service.ExchangeService;
import com.travel.wallet.service.ReportService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class WalletControllerTest {
    private ExchangeService exchangeService;
    private ExpenseService expenseService;
    private ReportService reportService;
    private WalletController controller;

    @BeforeEach
    void setUp() {
        exchangeService = mock(ExchangeService.class);
        expenseService = mock(ExpenseService.class);
        reportService = mock(ReportService.class);

        controller = new WalletController(exchangeService, expenseService, reportService);
    }

    @Test
    void shouldConvertCurrency() {
        Money converted = new Money(new BigDecimal("1150"), "SEK");

        when(exchangeService.convert(any(Money.class), eq("SEK"))).thenReturn(converted);

        Money result = controller.convert("100", "EUR", "SEK");

        assertSame(converted, result);

        verify(exchangeService).convert(argThat(money ->
                money.getAmount().equals(new BigDecimal("100")) &&
                money.getCurrency().equals("EUR")), eq("SEK"));
    }

    @Test
    void shouldRejectInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> controller.convert("abc", "EUR", "SEK"));
        verifyNoInteractions(exchangeService);
    }

    @Test
    void shouldAddExpense() {
        LocalDate date = LocalDate.of(2026,12,12);

        controller.addExpense("Dinner", "100", "EUR", date);

        verify(expenseService).addExpense(
                eq("Dinner"),
                argThat(money ->
                        money.getAmount().equals(new BigDecimal("100"))
                        && money.getCurrency().equals("EUR")
                ),
                eq(date)
            );
    }

    @Test
    void shouldSetBudgetAndCalculateRemaining() {
        Money remaining = new Money(new BigDecimal("8000"), "SEK");

        when(reportService.getRemainingBudget(any(Money.class))).thenReturn(remaining);

        controller.setBudget("10000");

        assertEquals(new BigDecimal("10000"), controller.getBudget().getAmount());
        assertEquals(remaining, controller.getRemainingBudget());

        verify(reportService).getRemainingBudget(controller.getBudget());
    }

    @Test
    void shouldRejectNegativeBudget() {
        assertThrows(
                IllegalArgumentException.class,
                () -> controller.setBudget("-1000")
        );
    }

    @Test
    void shouldListAndDeleteExpense() {
        UUID id = UUID.randomUUID();

        Money money = new Money(new BigDecimal("100"), "SEK");

        Expense expense = new Expense(id, "Dinner", money, money, LocalDate.of(2026,12,12));

        when(expenseService.getExpenses()).thenReturn(List.of(expense));

        when(expenseService.deleteExpense(id)).thenReturn(true);

        assertEquals(List.of(expense), controller.getExpenses());
        assertTrue(controller.deleteExpense(id));

        verify(expenseService).getExpenses();
        verify(expenseService).deleteExpense(id);
    }
}
