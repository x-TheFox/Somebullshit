package com.bank.model;

public class CurrentAccount extends Account {

    public static final double MIN_OPENING = 5000;
    public static final double OVERDRAFT_LIMIT = 5000;

    public CurrentAccount(Customer owner, double openingBalance) {
        super(owner, openingBalance);
    }

    public CurrentAccount(int accNo, Customer owner, double balance, boolean active, boolean frozen) {
        super(accNo, owner, balance, active, frozen);
    }

    @Override
    public String getAccountType() { return "Current"; }

    @Override
    public double getMinimumBalance() { return -OVERDRAFT_LIMIT; }

    @Override
    public double getAvailableBalance() {
        return getBalance() + OVERDRAFT_LIMIT;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Overdraft: %.0f", OVERDRAFT_LIMIT);
    }
}
