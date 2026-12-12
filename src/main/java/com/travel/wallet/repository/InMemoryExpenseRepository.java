package com.travel.wallet.repository;

import com.travel.wallet.model.Expense;
import java.util.UUID;
import java.util.List;

public class InMemoryExpenseRepository implements ExpenseRepository {
    @Override
    public void save(Expense expense) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<Expense> findAll() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public boolean deleteById(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
