package com.banking.controller;

import com.banking.service.AccountService;
import com.banking.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * BankingController — REST APIs (Challenge Requirement 4)
 *
 * Exposes the internal banking operations as REST endpoints.
 *
 * Dependencies (AccountService and AuditService) are injected
 * via Constructor Injection.
 */
@RestController
public class BankingController {

    private final AccountService accountService;
    private final AuditService auditService;

    public BankingController(AccountService accountService, AuditService auditService) {
        this.accountService = accountService;
        this.auditService = auditService;
    }

    /**
     * GET /balance/{accNo}
     * Returns the current balance of the specified account.
     */
    @GetMapping("/balance/{accNo}")
    public ResponseEntity<String> getBalance(@PathVariable Long accNo) {
        try {
            Double balance = accountService.getBalance(accNo);
            return ResponseEntity.ok("Balance for account " + accNo + " is ₹" + balance);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * POST /deposit
     * Expects JSON: { "accNo": 1001, "amount": 5000 }
     */
    @PostMapping("/deposit")
    public ResponseEntity<String> deposit(@RequestBody Map<String, Object> payload) {
        try {
            Long accNo = Long.valueOf(payload.get("accNo").toString());
            Double amount = Double.valueOf(payload.get("amount").toString());
            accountService.deposit(accNo, amount);
            return ResponseEntity.ok("Successfully deposited ₹" + amount + " into account " + accNo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Deposit Failed: " + e.getMessage());
        }
    }

    /**
     * POST /withdraw
     * Expects JSON: { "accNo": 1002, "amount": 2000 }
     */
    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@RequestBody Map<String, Object> payload) {
        try {
            Long accNo = Long.valueOf(payload.get("accNo").toString());
            Double amount = Double.valueOf(payload.get("amount").toString());
            accountService.withdraw(accNo, amount);
            return ResponseEntity.ok("Successfully withdrew ₹" + amount + " from account " + accNo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Withdrawal Failed: " + e.getMessage());
        }
    }

    /**
     * POST /transfer
     * Expects JSON: { "fromAcc": 1003, "toAcc": 1001, "amount": 60000 }
     */
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody Map<String, Object> payload) {
        try {
            Long fromAcc = Long.valueOf(payload.get("fromAcc").toString());
            Long toAcc = Long.valueOf(payload.get("toAcc").toString());
            Double amount = Double.valueOf(payload.get("amount").toString());
            accountService.transfer(fromAcc, toAcc, amount);
            return ResponseEntity.ok("Successfully transferred ₹" + amount + " from account " + fromAcc + " to account " + toAcc);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Transfer Failed: " + e.getMessage());
        }
    }

    /**
     * GET /audit
     * Returns the list of all successful transaction logs.
     */
    @GetMapping("/audit")
    public ResponseEntity<List<String>> getAuditLogs() {
        return ResponseEntity.ok(auditService.getLogs());
    }
}
