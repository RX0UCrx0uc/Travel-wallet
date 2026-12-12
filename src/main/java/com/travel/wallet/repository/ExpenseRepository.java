package com.travel.wallet.repository;

import com.travel.wallet.model.Expense;

import java.util.List;
import java.util.UUID;

public interface ExpenseRepository {

    void save(Expense expense);

    List<Expense> findAll();

    boolean deleteById(UUID id);
}
