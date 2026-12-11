package com.travel.wallet.infrastructure;

import com.travel.wallet.model.ExchangeRate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
}
