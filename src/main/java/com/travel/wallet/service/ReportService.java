package com.travel.wallet.service;

import com.travel.wallet.model.Money;
import com.travel.wallet.repository.ExpenseRepository;

public class ReportService {

    public ReportService(ExpenseRepository repository, String baseCurrency) {}

    public Money getTotalExpenses() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Money getRemainingBudget(Money budget) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
