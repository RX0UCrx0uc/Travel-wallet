package com.travel.wallet.service;

import com.travel.wallet.model.Expense;
import com.travel.wallet.model.Money;
import com.travel.wallet.repository.ExpenseRepository;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ExpenseService {
    private final ExpenseRepository repository;
    private final ExchangeService exchangeService;
    private final String baseCurrency;

    public ExpenseService(
            ExpenseRepository repository,
            ExchangeService exchangeService,
            String baseCurrency
    ) {
        this.repository = repository;
        this.exchangeService = exchangeService;
        Currency.getInstance(baseCurrency);
        this.baseCurrency = baseCurrency;
    }

    public Expense addExpense(String description, Money amount, LocalDate date) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be blank");
        }

        if (amount == null || amount.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        Objects.requireNonNull(date);

        Money converted = exchangeService.convert(amount, baseCurrency);

        Expense expense = new Expense(UUID.randomUUID(), description, amount, converted, date);
        repository.save(expense);
        return expense;
    }

    public List<Expense> getExpenses() {
        return repository.findAll();
    }

    public boolean deleteExpense(UUID id) {
        return repository.deleteById(id);
    }
}
