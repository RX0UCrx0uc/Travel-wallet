package com.travel.wallet.infrastructure;

import java.math.BigDecimal;

@FunctionalInterface
public interface RateProvider {
    BigDecimal getRate(String from, String to);
}
