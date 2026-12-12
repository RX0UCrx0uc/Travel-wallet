package com.travel.wallet.repository;

import com.travel.wallet.model.Expense;
import java.util.UUID;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class InMemoryExpenseRepository implements ExpenseRepository {
    private final Map<UUID, Expense> expenses = new LinkedHashMap<>();

    @Override
    public void save(Expense expense) {
        Objects.requireNonNull(expense);
        expenses.put(expense.id(), expense);
    }

    @Override
    public List<Expense> findAll() {
        return List.copyOf(expenses.values());
    }

    @Override
    public boolean deleteById(UUID id) {
        return expenses.remove(id) != null;
    }
}
