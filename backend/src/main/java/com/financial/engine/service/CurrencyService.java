package com.financial.engine.service;

import com.financial.engine.domain.ExchangeRate;
import com.financial.engine.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final ExchangeRateRepository exchangeRateRepository;

    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return BigDecimal.ONE;
        }

        // Direct rate
        Optional<ExchangeRate> directRate = exchangeRateRepository.findByFromCurrencyAndToCurrency(fromCurrency, toCurrency);
        if (directRate.isPresent()) {
            return directRate.get().getRate();
        }

        // Inverse rate
        Optional<ExchangeRate> inverseRate = exchangeRateRepository.findByFromCurrencyAndToCurrency(toCurrency, fromCurrency);
        if (inverseRate.isPresent()) {
            return BigDecimal.ONE.divide(inverseRate.get().getRate(), 6, RoundingMode.HALF_EVEN);
        }

        // USD Pivot rate
        Optional<ExchangeRate> fromToUsd = exchangeRateRepository.findByFromCurrencyAndToCurrency(fromCurrency, "USD");
        Optional<ExchangeRate> usdToTarget = exchangeRateRepository.findByFromCurrencyAndToCurrency("USD", toCurrency);

        if (fromToUsd.isPresent() && usdToTarget.isPresent()) {
            return fromToUsd.get().getRate().multiply(usdToTarget.get().getRate()).setScale(6, RoundingMode.HALF_EVEN);
        }

        throw new IllegalArgumentException("Exchange rate not available for " + fromCurrency + " to " + toCurrency);
    }

    public BigDecimal convertAmount(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return amount.setScale(4, RoundingMode.HALF_EVEN);
        }
        BigDecimal rate = getExchangeRate(fromCurrency, toCurrency);
        return amount.multiply(rate).setScale(4, RoundingMode.HALF_EVEN);
    }
}
