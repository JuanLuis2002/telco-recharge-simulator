package com.telco.recharge.repository;

import com.telco.recharge.domain.LineBalance;
import com.telco.recharge.support.Timestamps;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.function.IntSupplier;

@Repository
public class LineBalanceRepository {

    // SQLite REAL introduce ruido binario (ej. 10.149999...); se normaliza a 4 decimales.
    private static final RowMapper<LineBalance> ROW_MAPPER = (rs, rowNum) -> new LineBalance(
            rs.getLong("id"),
            rs.getLong("phone_line_id"),
            money(rs.getBigDecimal("balance_usd")),
            rs.getLong("data_mb"),
            Timestamps.parse(rs.getString("updated_at")));

    private static BigDecimal money(BigDecimal value) {
        return value == null ? null : value.setScale(4, RoundingMode.HALF_UP);
    }

    private final JdbcTemplate jdbcTemplate;

    public LineBalanceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<LineBalance> findByPhoneLineId(long phoneLineId) {
        List<LineBalance> found = jdbcTemplate.query(
                "SELECT id, phone_line_id, balance_usd, data_mb, updated_at "
                        + "FROM line_balances WHERE phone_line_id = ?",
                ROW_MAPPER, phoneLineId);
        return found.stream().findFirst();
    }

    public int updateBalance(long phoneLineId, BigDecimal balanceUsd, long dataMb) {
        return jdbcTemplate.update(
                "UPDATE line_balances SET balance_usd = ?, data_mb = ?, updated_at = ? "
                        + "WHERE phone_line_id = ?",
                balanceUsd, dataMb, Timestamps.now(), phoneLineId);
    }

    /**
     * Error 3 (concurrencia): acredita USD y/o datos de forma atomica
     * para que las recargas concurrentes no pierdan actualizaciones.
     */
    public int creditBalance(long phoneLineId, BigDecimal usdDelta, long dataMbDelta) {
        return executeWithBusyRetry(() -> jdbcTemplate.update(
                "UPDATE line_balances SET balance_usd = balance_usd + ?, data_mb = data_mb + ?, "
                        + "updated_at = ? WHERE phone_line_id = ?",
                usdDelta, dataMbDelta, Timestamps.now(), phoneLineId));
    }

    /**
     * Error 3 (concurrencia): debita USD y datos de forma atomica solo si hay saldo y paquete.
     * Devuelve 0 si no se actualizo la fila por fondos o paquete insuficientes.
     */
    public int debitIfSufficient(long phoneLineId, BigDecimal usdAmount, long dataMbAmount) {
        return executeWithBusyRetry(() -> jdbcTemplate.update(
                "UPDATE line_balances SET balance_usd = balance_usd - ?, data_mb = data_mb - ?, "
                        + "updated_at = ? WHERE phone_line_id = ? AND balance_usd >= ? AND data_mb >= ?",
                usdAmount, dataMbAmount, Timestamps.now(), phoneLineId, usdAmount, dataMbAmount));
    }

    public long insert(long phoneLineId, BigDecimal balanceUsd, long dataMb) {
        jdbcTemplate.update(
                "INSERT INTO line_balances (phone_line_id, balance_usd, data_mb, updated_at) "
                        + "VALUES (?, ?, ?, ?)",
                phoneLineId, balanceUsd, dataMb, Timestamps.now());
        return jdbcTemplate.queryForObject("SELECT last_insert_rowid()", Long.class);
    }

    // Reintenta si SQLite responde SQLITE_BUSY bajo dos writers a la vez.
    private int executeWithBusyRetry(IntSupplier action) {
        int attempts = 0;
        while (true) {
            try {
                return action.getAsInt();
            } catch (DataAccessException exception) {
                if (++attempts >= 10 || !isSqliteBusy(exception)) {
                    throw exception;
                }
                try {
                    Thread.sleep(25L * attempts);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw exception;
                }
            }
        }
    }

    private static boolean isSqliteBusy(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            String message = current.getMessage();
            if (message != null
                    && (message.contains("SQLITE_BUSY") || message.contains("database is locked"))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
