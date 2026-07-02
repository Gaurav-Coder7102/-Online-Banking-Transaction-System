package com.banking.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AuditService — Challenge Requirement 3
 *
 * IoC Concept:
 *   @Service marks this as a Spring-managed bean.
 *   It is injected into BankingAspect via Constructor Injection.
 *
 * Purpose:
 *   Stores an audit trail of all successful banking transactions
 *   in an in-memory List<String>.
 *
 *   AOP (AfterReturning advice in BankingAspect) calls addLog()
 *   automatically after every successful service method —
 *   without modifying any business code.
 *
 * Log Format:
 *   2026-06-16 10:30 | Deposit | Account: 1001 | Amount: ₹5000 | SUCCESS
 */
@Service
public class AuditService {

    // ─── In-memory audit log store ─────────────────────────────────────────────
    private final List<String> auditLogs = new ArrayList<>();

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ─── Add Log ───────────────────────────────────────────────────────────────

    /**
     * Append a new audit log entry.
     * Called by BankingAspect's AfterReturning advice on successful transactions.
     *
     * @param operation   e.g. "Deposit", "Withdraw", "Transfer", "Balance Inquiry"
     * @param accountNo   primary account number involved
     * @param amount      transaction amount (null for balance inquiry)
     */
    public void addLog(String operation, Long accountNo, Double amount) {
        String timestamp = LocalDateTime.now().format(FORMATTER);

        String logEntry;
        if (amount != null) {
            logEntry = String.format(
                "%s | %-16s | Account: %-6d | Amount: ₹%-10.2f | SUCCESS",
                timestamp, operation, accountNo, amount
            );
        } else {
            logEntry = String.format(
                "%s | %-16s | Account: %-6d | SUCCESS",
                timestamp, operation, accountNo
            );
        }

        auditLogs.add(logEntry);
        System.out.println("  [AuditService] Log stored: " + logEntry);
    }

    // ─── Get All Logs ──────────────────────────────────────────────────────────

    /**
     * Return an unmodifiable view of all audit log entries.
     *
     * @return read-only List of audit log strings
     */
    public List<String> getLogs() {
        return Collections.unmodifiableList(auditLogs);
    }

    // ─── Clear Logs ────────────────────────────────────────────────────────────

    /**
     * Clear all audit logs (useful for testing).
     */
    public void clearLogs() {
        auditLogs.clear();
    }
}
