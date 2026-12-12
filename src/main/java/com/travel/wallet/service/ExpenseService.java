package com.travel.wallet.service;

import com.travel.wallet.model.ExchangeRate;
import com.travel.wallet.model.Expense;
import com.travel.wallet.model.Money;
import com.travel.wallet.repository.ExpenseRepository;

import java.util.List;
import java.time.LocalDate;
import java.util.UUID;

public class ExpenseService {
    public ExpenseService(
            ExpenseRepository repository,
            ExchangeService exchangeService,
            String baseCurrency
    ) {}

    public Expense addExpense(String description, Money amount, LocalDate date) {
        throw new UnsupportedOperationException();
    }

    public List<Expense> getExpenses() {
        throw new UnsupportedOperationException();
    }

    public boolean deleteExpense(UUID id) {
        throw new UnsupportedOperationException();
    }
}
