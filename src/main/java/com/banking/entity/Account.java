package com.banking.entity;

/**
 * Account Entity — represents a bank account.
 *
 * IoC Note: This is a plain Java object (POJO) managed as data.
 * Spring manages the beans that USE this entity (@Repository, @Service).
 */
public class Account {

    private Long   accountNumber;
    private String customerName;
    private Double balance;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public Account() {}

    public Account(Long accountNumber, String customerName, Double balance) {
        this.accountNumber = accountNumber;
        this.customerName  = customerName;
        this.balance       = balance;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public Long getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(Long accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    // ─── toString ──────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return "Account{" +
               "accountNumber=" + accountNumber +
               ", customerName='" + customerName + '\'' +
               ", balance=" + balance +
               '}';
    }
}
