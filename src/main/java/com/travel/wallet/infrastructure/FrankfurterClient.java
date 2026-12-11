package com.travel.wallet.infrastructure;

import com.travel.wallet.model.ExchangeRate;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.time.DateTimeException;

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

            return parseResponse(response.body());

        } catch (IOException e) {
            throw new IllegalStateException("Could not get rate ", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Exchange rate request interrupted", e);
        }
    }

    private record RateResponse(String date, String base, String quote, BigDecimal rate) {}

    private ExchangeRate parseResponse(String body) {
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("Invalid exchange rate response");
        }

        try {
            RateResponse data = objectMapper.readValue( body, RateResponse.class);

            if (data == null || data.date() == null || data.quote() == null || data.rate() == null) {
                throw new IllegalStateException("Invalid exchange rate response");
            }
            return new ExchangeRate(
                    data.base(),
                    data.quote(),
                    data.rate(),
                    LocalDate.parse(data.date())
            );
        } catch (JsonProcessingException | DateTimeException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid exchange rate response", e);
        }
    }
}
