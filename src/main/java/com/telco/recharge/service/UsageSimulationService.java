package com.telco.recharge.service;

import com.telco.recharge.domain.LineBalance;
import com.telco.recharge.domain.PhoneLine;
import com.telco.recharge.domain.RateTariff;
import com.telco.recharge.domain.TransactionStatus;
import com.telco.recharge.domain.TransactionType;
import com.telco.recharge.domain.UsageSimulationResult;
import com.telco.recharge.repository.LineBalanceRepository;
import com.telco.recharge.repository.PhoneLineRepository;
import com.telco.recharge.repository.RateTariffRepository;
import com.telco.recharge.repository.UsageTransactionRepository;
import com.telco.recharge.support.Timestamps;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Simulates network usage against a line: minutes, SMS or megabytes.
 *
 * <p>Navigation is consumed from the data package first; whatever does not fit is billed per
 * megabyte against the USD balance. A simulation that cannot be paid is rejected.</p>
 */
@Service
public class UsageSimulationService {

    private final PhoneLineRepository lines;
    private final LineBalanceRepository balances;
    private final RateTariffRepository tariffs;
    private final UsageTransactionRepository transactions;
    private final ChargeCalculator calculator;

    public UsageSimulationService(PhoneLineRepository lines,
                                  LineBalanceRepository balances,
                                  RateTariffRepository tariffs,
                                  UsageTransactionRepository transactions,
                                  ChargeCalculator calculator) {
        this.lines = lines;
        this.balances = balances;
        this.tariffs = tariffs;
        this.transactions = transactions;
        this.calculator = calculator;
    }

    public UsageSimulationResult simulate(String msisdn, TransactionType transactionType, BigDecimal quantity) {
        PhoneLine line = lines.findByMsisdn(msisdn)
                .orElseThrow(() -> new LineNotFoundException(msisdn));
        LineBalance balance = balances.findByPhoneLineId(line.id())
                .orElseThrow(() -> new BalanceNotFoundException(msisdn));
        RateTariff tariff = tariffs.findByTransactionType(transactionType);
        if (tariff == null) {
            throw new IllegalStateException("No tariff configured for " + transactionType);
        }

        BigDecimal newBalanceUsd = balance.balanceUsd();
        long newDataMb = balance.dataMb();
        BigDecimal chargedUsd = BigDecimal.ZERO;
        BigDecimal dataMbConsumed = BigDecimal.ZERO;

        switch (transactionType) {
            case CALL_MIN, SMS -> {
                BigDecimal charge = calculator.charge(tariff, quantity);
                if (charge.compareTo(balance.balanceUsd()) > 0) {
                    return rejected(line, transactionType, quantity, balance);
                }
                chargedUsd = charge;
                newBalanceUsd = balance.balanceUsd().subtract(charge);
            }
            case NAVIGATION_MB -> {
                long requestedMb = quantity.longValue();
                long fromPackage = Math.min(balance.dataMb(), requestedMb);
                long excessMb = requestedMb - fromPackage;
                BigDecimal charge = calculator.charge(tariff, BigDecimal.valueOf(excessMb));
                if (charge.compareTo(balance.balanceUsd()) > 0) {
                    return rejected(line, transactionType, quantity, balance);
                }
                chargedUsd = charge;
                dataMbConsumed = BigDecimal.valueOf(requestedMb);
                newDataMb = balance.dataMb() - fromPackage;
                newBalanceUsd = balance.balanceUsd().subtract(charge);
            }
        }

        balances.updateBalance(line.id(), newBalanceUsd, newDataMb);
        long transactionId = transactions.insert(line.id(), transactionType, quantity, chargedUsd,
                dataMbConsumed, TransactionStatus.COMPLETED, null);

        return new UsageSimulationResult(transactionId, line.msisdn(), transactionType, quantity,
                chargedUsd, dataMbConsumed, TransactionStatus.COMPLETED, null, newBalanceUsd, newDataMb,
                Instant.now());
    }

    private UsageSimulationResult rejected(PhoneLine line,
                                           TransactionType transactionType,
                                           BigDecimal quantity,
                                           LineBalance balance) {
        String reason = "INSUFFICIENT_BALANCE";
        return new UsageSimulationResult(0L, line.msisdn(), transactionType, quantity,
                BigDecimal.ZERO, BigDecimal.ZERO, TransactionStatus.REJECTED, reason,
                balance.balanceUsd(), balance.dataMb(), Timestamps.parse(Timestamps.now()));
    }
}
