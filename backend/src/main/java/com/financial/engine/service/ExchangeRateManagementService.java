package com.financial.engine.service;

import com.financial.engine.domain.ExchangeRate;
import com.financial.engine.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExchangeRateManagementService {

    private final ExchangeRateRepository exchangeRateRepository;

    @Transactional(readOnly = true)
    public List<ExchangeRate> getAllRates() {
        return exchangeRateRepository.findAll();
    }

    @Transactional
    public ExchangeRate updateRateAndSpread(String from, String to, BigDecimal newRate, BigDecimal newSpread) {
        String fromCurr = from.toUpperCase();
        String toCurr = to.toUpperCase();

        ExchangeRate rateEntity = exchangeRateRepository.findByFromCurrencyAndToCurrency(fromCurr, toCurr)
                .orElseGet(() -> ExchangeRate.builder()
                        .fromCurrency(fromCurr)
                        .toCurrency(toCurr)
                        .rate(newRate)
                        .spreadPercentage(newSpread != null ? newSpread : new BigDecimal("0.0050"))
                        .build());

        if (newRate != null) {
            rateEntity.setRate(newRate);
        }
        if (newSpread != null) {
            rateEntity.setSpreadPercentage(newSpread);
        }

        ExchangeRate saved = exchangeRateRepository.save(rateEntity);
        log.info("Updated FX Rate [{}/{}] Rate: {}, Spread Markup: {}%", fromCurr, toCurr, saved.getRate(), saved.getSpreadPercentage().multiply(new BigDecimal("100")));
        return saved;
    }
}
