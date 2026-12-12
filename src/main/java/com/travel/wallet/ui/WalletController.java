package com.travel.wallet.ui;

import com.travel.wallet.model.Money;
import com.travel.wallet.model.Expense;
import com.travel.wallet.service.ExchangeService;
import com.travel.wallet.service.ExpenseService;
import com.travel.wallet.service.ReportService;

import java.math.BigDecimal;
import java.util.Locale;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class WalletController {
    private final ExchangeService exchangeService;
    private final ExpenseService expenseService;
    private final ReportService reportService;

    private Money budget = new Money(new BigDecimal("10000"), "SEK");

    public WalletController(
            ExchangeService exchangeService,
            ExpenseService expenseService,
            ReportService reportService
    ) {
        this.exchangeService = exchangeService;
        this.expenseService = expenseService;
        this.reportService = reportService;
    }

    private Money parseMoney(String amount, String currency) {
        return new Money(
                new BigDecimal(amount.trim()),
                currency.trim().toUpperCase(Locale.ROOT)
        );
    }

    public Money convert(String amount, String from, String to) {
        Money money = parseMoney(amount, from);

        return exchangeService.convert(money, to.trim().toUpperCase(Locale.ROOT));
    }

    public Expense addExpense(String description, String amount, String currency, LocalDate date) {
        return expenseService.addExpense(description, parseMoney(amount, currency), date);
    }

    public List<Expense> getExpenses() {
        return expenseService.getExpenses();
    }

    public boolean deleteExpense(UUID id) {
        return expenseService.deleteExpense(id);
    }

    public void setBudget(String amount) {
        Money newbudget = parseMoney(amount, "SEK");

        if (newbudget == null || newbudget.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Invalid budget");
        }
        budget = newbudget;
    }

    public Money getBudget() {
        return budget;
    }

    public Money getTotalExpenses() {
        return reportService.getTotalExpenses();
    }

    public Money getRemainingBudget() {
        return reportService.getRemainingBudget(budget);
    }
}
