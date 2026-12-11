package com.travel.wallet.infrastructure;

import com.travel.wallet.model.ExchangeRate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Currency;

public class FrankfurterClient implements RateProvider {
    private static final String BASE_URL = "https://api.frankfurter.dev/v2/rate/";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FrankfurterClient(HttpClient httpClient) {
        if (httpClient == null) {
            throw new IllegalArgumentException("httpClient cannot be null");
        }

        this.httpClient = httpClient;
    }

    @Override
    public ExchangeRate getRate(String from, String to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Arguments cannot be null");
        }

        Currency.getInstance(from);
        Currency.getInstance(to);

        String url = BASE_URL + from + "/" + to;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new IllegalStateException("HTTP error: " + response.statusCode());
            }

            RateResponse data = objectMapper.readValue(response.body(), RateResponse.class);

            return new ExchangeRate(data.base(), data.quote(), data.rate(), LocalDate.parse(data.date()));
        } catch (IOException e) {
            throw new IllegalStateException("Could not get rate ", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Exchange rate request interrupted", e);
        }
    }

    private record RateResponse(String date, String base, String quote, BigDecimal rate) {}
}
