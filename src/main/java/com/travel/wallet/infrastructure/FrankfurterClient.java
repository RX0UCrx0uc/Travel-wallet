package com.travel.wallet.infrastructure;

import com.travel.wallet.model.ExchangeRate;
import java.net.http.HttpClient;

public class FrankfurterClient implements RateProvider {
    private final HttpClient httpClient;

    public FrankfurterClient(HttpClient httpClient) {this.httpClient = httpClient;}

    @Override
    public ExchangeRate getRate(String from, String to) {
        throw new UnsupportedOperationException();
    }
}
