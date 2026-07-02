package com.banking.exception;

/**
 * Custom Runtime Exception thrown when a withdrawal or transfer
 * is attempted but the account does not have sufficient balance.
 *
 * AOP Note: The @AfterThrowing advice in BankingAspect intercepts
 * this exception and logs the failure reason automatically.
 */
public class InsufficientBalanceException extends RuntimeException {

    private final Long   accountNumber;
    private final Double availableBalance;
    private final Double requestedAmount;

    public InsufficientBalanceException(Long accountNumber,
                                        Double availableBalance,
                                        Double requestedAmount) {
        super(String.format(
            "Insufficient Balance! Account: %d | Available: ₹%.2f | Requested: ₹%.2f",
            accountNumber, availableBalance, requestedAmount
        ));
        this.accountNumber    = accountNumber;
        this.availableBalance = availableBalance;
        this.requestedAmount  = requestedAmount;
    }

    public Long getAccountNumber() {
        return accountNumber;
    }

    public Double getAvailableBalance() {
        return availableBalance;
    }

    public Double getRequestedAmount() {
        return requestedAmount;
    }
}
