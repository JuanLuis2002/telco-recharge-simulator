package com.telco.recharge.service;

import com.telco.recharge.domain.RateTariff;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Prices a quantity of billable units with the tariff of the requested transaction. */
@Component
public class ChargeCalculator {

    public BigDecimal charge(RateTariff tariff, BigDecimal quantity) {
        // Error 6 (negocio): antes se multiplicaba con double. Se corrigio usando BigDecimal.
        return tariff.costUsd().multiply(quantity).setScale(4, RoundingMode.HALF_UP);
    }
}
