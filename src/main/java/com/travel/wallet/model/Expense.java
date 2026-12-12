package com.travel.wallet.model;

import java.time.LocalDate;
import java.util.UUID;

public record Expense (UUID id,
                       String description,
                       Money originalAmount,
                       Money convertedAmount,
                       LocalDate date ){}
