package com.travel.wallet.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public record Expense (UUID id,
                       String description,
                       Money originalAmount,
                       Money convertedAmount,
                       LocalDate date ){

    public Expense {
        Objects.requireNonNull(id);
        Objects.requireNonNull(date);
        Objects.requireNonNull(originalAmount);
        Objects.requireNonNull(convertedAmount);

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description is null or empty");
        }

        if (originalAmount.getAmount().signum() <= 0 || convertedAmount.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Expense amount must be positive");
        }
    }
}
