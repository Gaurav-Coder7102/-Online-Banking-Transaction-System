package com.banking.repository;

import com.banking.entity.Account;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * AccountRepository — Data Access Layer
 *
 * IoC Concept:
 *   @Repository marks this class as a Spring-managed bean.
 *   Spring's IoC container creates and manages its lifecycle.
 *   It is injected into AccountServiceImpl via Constructor Injection.
 *
 * Data Storage:
 *   Uses an in-memory Map<Long, Account> (no database required).
 *   Pre-loaded with 3 accounts on application startup via @PostConstruct.
 */
@Repository
public class AccountRepository {

    // ─── In-memory data store ──────────────────────────────────────────────────
    private final Map<Long, Account> accountStore = new HashMap<>();

    /**
     * @PostConstruct — called by Spring AFTER this bean is fully initialized.
     * Loads initial data: Amit (1001), Neha (1002), Rahul (1003).
     */
    @PostConstruct
    public void initData() {
        accountStore.put(1001L, new Account(1001L, "Amit",  50000.0));
        accountStore.put(1002L, new Account(1002L, "Neha",  30000.0));
        accountStore.put(1003L, new Account(1003L, "Rahul", 70000.0));

        System.out.println("=================================================");
        System.out.println("  AccountRepository: Initial data loaded.");
        System.out.println("  Account 1001 - Amit  : ₹50,000");
        System.out.println("  Account 1002 - Neha  : ₹30,000");
        System.out.println("  Account 1003 - Rahul : ₹70,000");
        System.out.println("=================================================");
    }

    // ─── CRUD Operations ───────────────────────────────────────────────────────

    /**
     * Find an account by account number.
     *
     * @param accountNumber the account number to look up
     * @return Optional containing the Account if found, or empty Optional
     */
    public Optional<Account> findById(Long accountNumber) {
        return Optional.ofNullable(accountStore.get(accountNumber));
    }

    /**
     * Save (insert or update) an account in the store.
     *
     * @param account the Account object to persist
     */
    public void save(Account account) {
        accountStore.put(account.getAccountNumber(), account);
    }

    /**
     * Retrieve all accounts from the store.
     *
     * @return List of all Account objects
     */
    public List<Account> findAll() {
        return new ArrayList<>(accountStore.values());
    }

    /**
     * Check whether an account exists.
     *
     * @param accountNumber the account number to check
     * @return true if exists, false otherwise
     */
    public boolean existsById(Long accountNumber) {
        return accountStore.containsKey(accountNumber);
    }
}
