package com.telco.recharge.service;

import com.telco.recharge.domain.RateTariff;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Prices a quantity of billable units with the tariff of the requested transaction. */
@Component
public class ChargeCalculator {

    public BigDecimal charge(RateTariff tariff, BigDecimal quantity) {
        double unitCost = tariff.costUsd().doubleValue();
        double total = unitCost * quantity.doubleValue();
        return BigDecimal.valueOf(total);
    }
}
