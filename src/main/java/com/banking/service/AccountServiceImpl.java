package com.banking.service;

import com.banking.annotation.AdminOperation;
import com.banking.annotation.TrackTransaction;
import com.banking.entity.Account;
import com.banking.exception.InsufficientBalanceException;
import com.banking.repository.AccountRepository;
import org.springframework.stereotype.Service;

/**
 * AccountServiceImpl — Service Layer Implementation
 *
 * IoC Concept (Constructor Injection):
 *   AccountRepository is injected by Spring via the constructor.
 *   This is the PREFERRED way of injection (no @Autowired on field needed).
 *   NOT allowed: AccountRepository repo = new AccountRepository();
 *
 * AOP Annotations:
 *   @TrackTransaction — marks methods for Around advice (execution time tracking)
 *   @AdminOperation   — marks transfer() as sensitive (Before advice prints alert)
 *
 * Business Rules enforced:
 *   - Deposit/Withdraw amount must be positive
 *   - Withdraw: balance must be sufficient
 *   - Transfer: validates source has sufficient balance
 */
@Service
public class AccountServiceImpl implements AccountService {

    // ─── Constructor Injection (IoC) ───────────────────────────────────────────
    private final AccountRepository accountRepository;

    /**
     * Spring injects AccountRepository here automatically.
     * No need for @Autowired when there is only one constructor.
     *
     * @param accountRepository the repository bean managed by Spring IoC
     */
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    // ─── deposit ───────────────────────────────────────────────────────────────

    /**
     * Deposit operation.
     * @TrackTransaction — AOP Around advice will measure execution time.
     *
     * Business Rule: amount must be positive.
     */
    @TrackTransaction
    @Override
    public void deposit(Long accNo, Double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Deposit amount must be positive. Provided: ₹" + amount);
        }

        Account account = getAccountOrThrow(accNo);
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);

        System.out.println("  [Service] Deposited ₹" + amount
                           + " into Account " + accNo
                           + " | New Balance: ₹" + account.getBalance());
    }

    // ─── withdraw ──────────────────────────────────────────────────────────────

    /**
     * Withdraw operation.
     * @TrackTransaction — AOP Around advice will measure execution time.
     *
     * Business Rules:
     *   1. Amount must be positive.
     *   2. Balance must be sufficient; otherwise throws InsufficientBalanceException.
     */
    @TrackTransaction
    @Override
    public void withdraw(Long accNo, Double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Withdrawal amount must be positive. Provided: ₹" + amount);
        }

        Account account = getAccountOrThrow(accNo);

        if (account.getBalance() < amount) {
            throw new InsufficientBalanceException(
                accNo, account.getBalance(), amount);
        }

        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);

        System.out.println("  [Service] Withdrawn ₹" + amount
                           + " from Account " + accNo
                           + " | New Balance: ₹" + account.getBalance());
    }

    // ─── getBalance ────────────────────────────────────────────────────────────

    /**
     * Balance Inquiry — no @TrackTransaction (as per requirements).
     * Returns the current balance for the given account.
     */
    @Override
    public Double getBalance(Long accNo) {
        Account account = getAccountOrThrow(accNo);
        System.out.println("  [Service] Balance for Account " + accNo
                           + " (" + account.getCustomerName() + ")"
                           + " : ₹" + account.getBalance());
        return account.getBalance();
    }

    // ─── transfer ──────────────────────────────────────────────────────────────

    /**
     * Fund Transfer operation.
     * @TrackTransaction — AOP Around advice will measure execution time.
     * @AdminOperation   — AOP Before advice prints "Sensitive Operation Detected".
     *
     * Business Rule: fromAcc must have sufficient balance.
     */
    @TrackTransaction
    @AdminOperation
    @Override
    public void transfer(Long fromAcc, Long toAcc, Double amount) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Transfer amount must be positive. Provided: ₹" + amount);
        }

        Account source      = getAccountOrThrow(fromAcc);
        Account destination = getAccountOrThrow(toAcc);

        if (source.getBalance() < amount) {
            throw new InsufficientBalanceException(
                fromAcc, source.getBalance(), amount);
        }

        source.setBalance(source.getBalance() - amount);
        destination.setBalance(destination.getBalance() + amount);

        accountRepository.save(source);
        accountRepository.save(destination);

        System.out.println("  [Service] Transferred ₹" + amount
                           + " from Account " + fromAcc
                           + " to Account " + toAcc);
    }

    // ─── Private Helper ────────────────────────────────────────────────────────

    /**
     * Fetches an account by account number, or throws if not found.
     *
     * @param accNo the account number to find
     * @return the Account object
     * @throws IllegalArgumentException if account does not exist
     */
    private Account getAccountOrThrow(Long accNo) {
        return accountRepository.findById(accNo)
            .orElseThrow(() -> new IllegalArgumentException(
                "Account not found: " + accNo));
    }
}
