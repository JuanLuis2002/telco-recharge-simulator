package com.telco.recharge.service;

import com.telco.recharge.domain.LineBalance;
import com.telco.recharge.domain.PhoneLine;
import com.telco.recharge.domain.RechargeResult;
import com.telco.recharge.domain.RechargeType;
import com.telco.recharge.repository.LineBalanceRepository;
import com.telco.recharge.repository.PhoneLineRepository;
import com.telco.recharge.repository.RechargeOperationRepository;
import com.telco.recharge.support.Timestamps;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Applies balance and data recharges to a phone line.
 *
 * <p>Unit rules: {@code BALANCE_USD} credits US dollars, {@code DATA_MB} credits megabytes and
 * {@code DATA_GB} credits gigabytes expressed in megabytes using the gigabyte definition of
 * 1 GB = 1024 MB.</p>
 */
@Service
public class RechargeService {

    private final PhoneLineRepository lines;
    private final LineBalanceRepository balances;
    private final RechargeOperationRepository operations;

    public RechargeService(PhoneLineRepository lines,
                           LineBalanceRepository balances,
                           RechargeOperationRepository operations) {
        this.lines = lines;
        this.balances = balances;
        this.operations = operations;
    }

    @Transactional
    public RechargeResult recharge(String msisdn, RechargeType rechargeType, BigDecimal amountInput) {
        PhoneLine line = lines.findByMsisdn(msisdn)
                .orElseThrow(() -> new LineNotFoundException(msisdn));
        balances.findByPhoneLineId(line.id())
                .orElseThrow(() -> new BalanceNotFoundException(msisdn));

        BigDecimal convertedUsd = null;
        BigDecimal convertedMb = null;
        BigDecimal usdDelta = BigDecimal.ZERO;
        long dataMbDelta = 0L;

        switch (rechargeType) {
            case BALANCE_USD -> {
                convertedUsd = amountInput;
                usdDelta = amountInput;
            }
            case DATA_MB -> {
                convertedMb = amountInput;
                dataMbDelta = amountInput.longValue();
            }
            case DATA_GB -> {
                // Error 1 (negocio): antes se multiplicaba por 1000. Se corrigio usando 1024 MB por GB.
                convertedMb = amountInput.multiply(BigDecimal.valueOf(1024));
                dataMbDelta = convertedMb.longValue();
            }
        }

        // Error 3 (concurrencia): credito atomico en vez de leer-calcular-escribir, para no perder updates.
        balances.creditBalance(line.id(), usdDelta, dataMbDelta);
        LineBalance updated = balances.findByPhoneLineId(line.id())
                .orElseThrow(() -> new BalanceNotFoundException(msisdn));

        long operationId = operations.insert(line.id(), rechargeType, amountInput, convertedUsd, convertedMb);

        return new RechargeResult(
                operationId,
                line.msisdn(),
                rechargeType,
                amountInput,
                convertedUsd,
                convertedMb,
                updated.balanceUsd(),
                updated.dataMb(),
                Timestamps.parse(Timestamps.now()));
    }
}
