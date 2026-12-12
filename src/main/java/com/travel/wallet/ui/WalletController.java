package com.travel.wallet.ui;

import com.travel.wallet.model.ExchangeRate;
import com.travel.wallet.model.Money;
import com.travel.wallet.model.Expense;
import com.travel.wallet.service.ExchangeService;
import com.travel.wallet.service.ExpenseService;
import com.travel.wallet.service.ExpenseService;
import com.travel.wallet.service.ReportService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class WalletController {
    public WalletController(
            ExchangeService exchangeService,
            ExpenseService expenseService,
            ReportService reportService
    ) {}

    public Money convert(String amount, String from, String to) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Expense addExpense(String from, String to, String currency, LocalDate date) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public List<Expense> getExpenses() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public boolean deleteExpense(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void setBudget(String amount) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Money getBudget() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Money getTotalExpenses() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public Money getRemainingBudget() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
