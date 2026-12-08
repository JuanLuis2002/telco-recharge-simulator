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
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public UsageSimulationResult simulate(String msisdn, TransactionType transactionType, BigDecimal quantity) {
        PhoneLine line = lines.findByMsisdn(msisdn)
                .orElseThrow(() -> new LineNotFoundException(msisdn));
        LineBalance balance = balances.findByPhoneLineId(line.id())
                .orElseThrow(() -> new BalanceNotFoundException(msisdn));
        RateTariff tariff = tariffs.findByTransactionType(transactionType);
        if (tariff == null) {
            throw new IllegalStateException("No tariff configured for " + transactionType);
        }

        BigDecimal chargedUsd = BigDecimal.ZERO;
        BigDecimal dataMbConsumed = BigDecimal.ZERO;
        long dataMbToDebit = 0L;

        switch (transactionType) {
            case CALL_MIN, SMS -> {
                chargedUsd = calculator.charge(tariff, quantity);
            }
            case NAVIGATION_MB -> {
                long requestedMb = quantity.longValue();
                long fromPackage = Math.min(balance.dataMb(), requestedMb);
                long excessMb = requestedMb - fromPackage;
                chargedUsd = calculator.charge(tariff, BigDecimal.valueOf(excessMb));
                dataMbConsumed = BigDecimal.valueOf(requestedMb);
                dataMbToDebit = fromPackage;
            }
        }

        // Error 3 (concurrencia): debito atomico condicionado al saldo disponible.
        int updated = balances.debitIfSufficient(line.id(), chargedUsd, dataMbToDebit);
        if (updated == 0) {
            return rejected(line, transactionType, quantity, balance);
        }

        LineBalance after = balances.findByPhoneLineId(line.id())
                .orElseThrow(() -> new BalanceNotFoundException(msisdn));
        long transactionId = transactions.insert(line.id(), transactionType, quantity, chargedUsd,
                dataMbConsumed, TransactionStatus.COMPLETED, null);

        return new UsageSimulationResult(transactionId, line.msisdn(), transactionType, quantity,
                chargedUsd, dataMbConsumed, TransactionStatus.COMPLETED, null, after.balanceUsd(), after.dataMb(),
                Instant.now());
    }

    private UsageSimulationResult rejected(PhoneLine line,
                                           TransactionType transactionType,
                                           BigDecimal quantity,
                                           LineBalance balance) {
        String reason = "INSUFFICIENT_BALANCE";
        // Error 5 (transacciones): antes el REJECTED no se guardaba. Ahora queda en el historial.
        long transactionId = transactions.insert(
                line.id(),
                transactionType,
                quantity,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                TransactionStatus.REJECTED,
                reason);
        return new UsageSimulationResult(transactionId, line.msisdn(), transactionType, quantity,
                BigDecimal.ZERO, BigDecimal.ZERO, TransactionStatus.REJECTED, reason,
                balance.balanceUsd(), balance.dataMb(), Timestamps.parse(Timestamps.now()));
    }
}
