package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.model.Expense;
import com.travel.wallet.repository.ExpenseRepository;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public class ReportService {

    private final ExpenseRepository repository;
    private final String baseCurrency;

    public ReportService(ExpenseRepository repository, String baseCurrency) {
        this.repository = Objects.requireNonNull(repository);

        Currency.getInstance(baseCurrency);
        this.baseCurrency = baseCurrency;
    }

    public Money getTotalExpenses() {
        Money total = new Money(BigDecimal.ZERO, baseCurrency);

        for (Expense expense : repository.findAll()) {
            total = total.add(expense.convertedAmount());
        }

        return total;
    }


    public Money getRemainingBudget(Money budget) {
        if (budget == null || !baseCurrency.equals(budget.getCurrency())) {
            throw new IllegalArgumentException("Invalid budget");
        }
        Money total = getTotalExpenses();
        Money remainingBudget = budget.subtract(total);
        return remainingBudget;
    }
}
