package com.banking.service;

/**
 * AccountService — Service Layer Interface
 *
 * IoC Concept:
 *   Programming to an interface allows Spring to inject the
 *   AccountServiceImpl implementation into the controller via DI,
 *   promoting loose coupling and testability.
 *
 * Business Operations:
 *   - deposit      : Add amount to account balance
 *   - withdraw     : Deduct amount from account balance
 *   - getBalance   : Retrieve current balance
 *   - transfer     : Move funds between two accounts
 */
public interface AccountService {

    /**
     * Deposit a positive amount into the specified account.
     *
     * @param accNo  the target account number
     * @param amount the amount to deposit (must be > 0)
     */
    void deposit(Long accNo, Double amount);

    /**
     * Withdraw a positive amount from the specified account.
     *
     * @param accNo  the source account number
     * @param amount the amount to withdraw (must be > 0 and <= balance)
     * @throws com.banking.exception.InsufficientBalanceException if balance is insufficient
     */
    void withdraw(Long accNo, Double amount);

    /**
     * Get the current balance of the specified account.
     *
     * @param accNo the account number to query
     * @return the current balance as a Double
     */
    Double getBalance(Long accNo);

    /**
     * Transfer amount from one account to another.
     *
     * @param fromAcc the source account number
     * @param toAcc   the destination account number
     * @param amount  the amount to transfer (must be > 0 and <= fromAcc balance)
     * @throws com.banking.exception.InsufficientBalanceException if source balance is insufficient
     */
    void transfer(Long fromAcc, Long toAcc, Double amount);
}
