package com.travel.wallet.infrastructure;

import com.travel.wallet.model.ExchangeRate;

import com.travel.wallet.service.ExchangeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.http.HttpTimeoutException;

public class FrankfurterClientTest {
    private HttpClient httpClient;
    private HttpResponse<String> response;
    private FrankfurterClient client;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        httpClient = mock(HttpClient.class);
        response = mock(HttpResponse.class);

        client = new FrankfurterClient(httpClient);
    }

    @Test
    void shouldGetExchangeRate() throws Exception {
        String json = """
            {
            "date": "2026-12-11",
            "base": "EUR",
            "quote": "SEK",
            "rate": 11.50
            }
            """;

        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(json);

        when(httpClient.<String>send(any(HttpRequest.class), any())).thenReturn(response);

        ExchangeRate result = client.getRate("EUR", "SEK");

        assertEquals("EUR", result.getFromCurrency());
        assertEquals("SEK", result.getToCurrency());
        assertEquals(new BigDecimal("11.50"), result.getRate());
        assertEquals(LocalDate.of(2026,12,11), result.getDate());

        ArgumentCaptor<HttpRequest> captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(httpClient).<String>send(captor.capture(), any());

        assertEquals(URI.create("https://api.frankfurter.dev/v2/rate/EUR/SEK"), captor.getValue().uri());

        assertEquals("GET", captor.getValue().method());
    }

    @Test
    void shouldRejectHttpError() throws Exception {
        when(response.statusCode()).thenReturn(500);
        when(httpClient.<String>send(any(HttpRequest.class), any())).thenReturn(response);

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                                                          () -> client.getRate("EUR", "SEK"));

        assertEquals("HTTP error: 500", exception.getMessage());
    }

    @Test
    void shouldHandleIOException() throws Exception {
        IOException cause = new IOException("Connection failed");
        when(httpClient.<String>send(any(HttpRequest.class), any())).thenThrow(cause);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> client.getRate("EUR", "SEK")
        );

        assertSame(cause, exception.getCause());
    }

    @Test
    void shouldHandleInterruptedException() throws Exception {
        InterruptedException cause = new InterruptedException("Request interrupted");

        when(httpClient.<String>send(any(HttpRequest.class), any())).thenThrow(cause);

        try{
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> client.getRate("EUR", "SEK")
            );

            assertSame(cause, exception.getCause());
            assertTrue(
                    Thread.currentThread().isInterrupted()
            );
        } finally {
            Thread.interrupted();
        }
    }

    @Test
    void shouldRejectNullHttpClient() {
        assertThrows(IllegalArgumentException.class, () -> new FrankfurterClient(null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ABC", "eur"})
    void shouldRejectInvalidFromCurrency(String from) {

        assertThrows(IllegalArgumentException.class, () -> client.getRate(from, "SEK"));

        verifyNoInteractions(httpClient);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ABC", "eur"})
    void shouldRejectInvalidToCurrency(String to) {

        assertThrows(IllegalArgumentException.class, () -> client.getRate("EUR", to));

        verifyNoInteractions(httpClient);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "invalid json",
            "null",
            "{}",
            """
            {"base": "EUR", "quote": "SEK", "rate": 11.50}        
            """,
            """
            {"date": "invalid", "base": "EUR", "quote": "SEK", "rate": 11.50}        
            """,
            """
            {"date": "2026-12-11", "base": "EUR", "quote": "SEK"}        
            """,
            """
            {"date": "2026-12-11", "base": "EUR", "quote": "SEK", "rate": 0}        
            """,
            """
            {"date": "2026-12-11", "base": "EUR", "quote": "SEK", "rate": -1}        
            """,
            """
            {"date": "2026-12-11", "base": "EUR", "rate": 11.50}        
            """,

    })
    void shouldRejectInvalidResponse(String json) throws Exception
        {
            when(response.statusCode()).thenReturn(200);
            when(response.body()).thenReturn(json);

            when(httpClient.<String>send(any(HttpRequest.class), any())).thenReturn(response);

            IllegalStateException exception = assertThrows(
                    IllegalStateException.class, () -> client.getRate("EUR", "SEK")
            );

            assertEquals("Invalid exchange rate response", exception.getMessage());
        }

    @Test
    void shouldHandleHttpTimeoutException() throws Exception {
        HttpTimeoutException cause = new HttpTimeoutException("Request timed out");

        when(httpClient.<String>send(any(HttpRequest.class), any())).thenThrow(cause);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> client.getRate("EUR", "SEK")
        );

        assertSame(cause, exception.getCause());
    }
}
