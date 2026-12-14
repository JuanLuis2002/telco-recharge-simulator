package com.telco.recharge.web;

import com.telco.recharge.AbstractApiTest;
import com.telco.recharge.web.dto.CustomerResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerApiTest extends AbstractApiTest {

    @Test
    void returnsCustomerWithItsLines() {
        CustomerResponse customer = get("/api/customers/1", CustomerResponse.class);

        assertThat(customer.id()).isEqualTo(1L);
        assertThat(customer.fullName()).isEqualTo("Ana Rivera");
        assertThat(customer.status()).isEqualTo("ACTIVE");
        assertThat(customer.lines()).isNotEmpty();
        assertThat(customer.lines())
                .allSatisfy(line -> {
                    assertThat(line.msisdn()).isNotBlank();
                    assertThat(line.balance()).isNotNull();
                    assertThat(line.balance().balanceUsd().signum()).isGreaterThanOrEqualTo(0);
                    assertThat(line.balance().dataMb()).isGreaterThanOrEqualTo(0);
                });
    }

    @Test
    void findsCustomerByDocumentNumber() {
        CustomerResponse customer = get("/api/customers?documentNumber=06123456-3", CustomerResponse.class);

        assertThat(customer.fullName()).isEqualTo("Carlos Mejia");
        assertThat(customer.lines())
                .extracting(CustomerResponse.LineDto::msisdn)
                .contains("50370003333", "50370005555");
        assertThat(customer.lines())
                .filteredOn(line -> "50370005555".equals(line.msisdn()))
                .singleElement()
                .extracting(CustomerResponse.LineDto::balance)
                .isNull();
    }

    @Test
    void findsCustomerByDocumentPrefix() {
        CustomerResponse customer = get("/api/customers?documentNumber=06123456", CustomerResponse.class);

        assertThat(customer.fullName()).isEqualTo("Carlos Mejia");
    }

    @Test
    void findsCustomerByMsisdn() {
        CustomerResponse customer = get("/api/customers?msisdn=" + ACTIVE_MSISDN, CustomerResponse.class);

        assertThat(customer.documentNumber()).isEqualTo("04512345-7");
    }

    @Test
    void findsCustomerByMsisdnPrefix() {
        CustomerResponse customer = get("/api/customers?msisdn=503700011", CustomerResponse.class);

        assertThat(customer.documentNumber()).isEqualTo("04512345-7");
    }
}
