package com.travel.wallet;

import com.travel.wallet.*;
import com.travel.wallet.infrastructure.FrankfurterClient;
import com.travel.wallet.infrastructure.RateProvider;
import com.travel.wallet.model.ExchangeRate;
import com.travel.wallet.model.Money;
import com.travel.wallet.service.ExchangeService;

import java.math.BigDecimal;
import java.net.http.HttpClient;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        HttpClient httpClient = HttpClient.newHttpClient();
        RateProvider provider = new FrankfurterClient(httpClient);
        ExchangeService service = new ExchangeService(provider);
        Money money = new Money(new BigDecimal("100"), "EUR");
        Money result = service.convert(money, "SEK");

        System.out.println(money.getAmount() + " " + money.getCurrency());
        System.out.println(result.getAmount() + " " + result.getCurrency());
    }
}