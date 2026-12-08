package com.telco.recharge.web;

import com.telco.recharge.AbstractApiTest;
import com.telco.recharge.web.dto.CustomerResponse;
import com.telco.recharge.web.dto.SimulationResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class UsageSimulationApiTest extends AbstractApiTest {

    @Test
    void completesAnSmsAndChargesTheTariff() {
        CustomerResponse before = get("/api/customers?msisdn=" + ACTIVE_MSISDN, CustomerResponse.class);
        BigDecimal balanceBefore = balanceOf(before).balanceUsd();

        SimulationResponse response = post("/api/lines/" + ACTIVE_MSISDN + "/transactions/simulate",
                Map.of("transactionType", "SMS", "quantity", 1),
                SimulationResponse.class);

        assertThat(response.status()).isEqualTo("COMPLETED");
        assertThat(response.transactionId()).isPositive();
        assertThat(response.chargedUsd()).isEqualByComparingTo("0.05");
        assertThat(response.balanceUsd()).isEqualByComparingTo(balanceBefore.subtract(new BigDecimal("0.05")));
        assertThat(response.failureReason()).isNull();
    }

    @Test
    void consumesMinutesFromTheBalance() {
        CustomerResponse before = get("/api/customers?msisdn=" + ACTIVE_MSISDN, CustomerResponse.class);
        BigDecimal balanceBefore = balanceOf(before).balanceUsd();

        SimulationResponse response = post("/api/lines/" + ACTIVE_MSISDN + "/transactions/simulate",
                Map.of("transactionType", "CALL_MIN", "quantity", 2),
                SimulationResponse.class);

        assertThat(response.status()).isEqualTo("COMPLETED");
        assertThat(response.chargedUsd()).isEqualByComparingTo("0.30");
        assertThat(response.balanceUsd()).isEqualByComparingTo(balanceBefore.subtract(response.chargedUsd()));
        assertThat(response.dataMbConsumed()).isEqualByComparingTo("0");
    }

    @Test
    void recordsRejectedUsageWhenBalanceIsInsufficient() {
        String lowBalanceMsisdn = "50370003333";
        int before = get("/api/lines/" + lowBalanceMsisdn + "/transactions", Object[].class).length;

        SimulationResponse response = post("/api/lines/" + lowBalanceMsisdn + "/transactions/simulate",
                Map.of("transactionType", "CALL_MIN", "quantity", 10),
                SimulationResponse.class);

        assertThat(response.status()).isEqualTo("REJECTED");
        assertThat(response.failureReason()).isEqualTo("INSUFFICIENT_BALANCE");
        assertThat(response.transactionId()).isPositive();

        Object[] after = get("/api/lines/" + lowBalanceMsisdn + "/transactions", Object[].class);
        assertThat(after).hasSize(before + 1);
    }

    @Test
    void rejectsNonPositiveQuantity() {
        org.springframework.web.client.RestClientResponseException error =
                org.assertj.core.api.Assertions.catchThrowableOfType(
                        () -> post("/api/lines/" + ACTIVE_MSISDN + "/transactions/simulate",
                                Map.of("transactionType", "SMS", "quantity", 0),
                                SimulationResponse.class),
                        org.springframework.web.client.RestClientResponseException.class);

        assertThat(error.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    void consumesNavigationData() {
        CustomerResponse before = get("/api/customers?msisdn=" + ACTIVE_MSISDN, CustomerResponse.class);
        long dataBefore = balanceOf(before).dataMb();

        SimulationResponse response = post("/api/lines/" + ACTIVE_MSISDN + "/transactions/simulate",
                Map.of("transactionType", "NAVIGATION_MB", "quantity", 100),
                SimulationResponse.class);

        assertThat(response.status()).isEqualTo("COMPLETED");
        assertThat(response.dataMbConsumed()).isEqualByComparingTo("100");
        assertThat(response.dataMb()).isEqualTo(dataBefore - 100);
    }

    @Test
    void recordsTheSimulationInTheUsageHistory() {
        int before = get("/api/lines/" + ACTIVE_MSISDN + "/transactions", Object[].class).length;

        post("/api/lines/" + ACTIVE_MSISDN + "/transactions/simulate",
                Map.of("transactionType", "SMS", "quantity", 1), SimulationResponse.class);

        Object[] after = get("/api/lines/" + ACTIVE_MSISDN + "/transactions", Object[].class);

        assertThat(after).hasSize(before + 1);
    }

    private static CustomerResponse.BalanceDto balanceOf(CustomerResponse customer) {
        return customer.lines().stream()
                .filter(line -> line.msisdn().equals(ACTIVE_MSISDN))
                .findFirst()
                .orElseThrow()
                .balance();
    }
}
