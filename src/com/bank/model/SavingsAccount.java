package com.bank.model;

import com.bank.util.Status;

public class SavingsAccount extends Account implements InterestBearing {

    public static final double INTEREST_RATE = 4.0;
    public static final double MIN_BALANCE = 1000;
    public static final double MAX_WITHDRAW_PER_TXN = 20000;

    public SavingsAccount(Customer owner, double openingBalance) {
        super(owner, openingBalance);
    }

    public SavingsAccount(int accNo, Customer owner, double balance, boolean active, boolean frozen) {
        super(accNo, owner, balance, active, frozen);
    }

    @Override
    public String getAccountType() { return "Savings"; }

    @Override
    public double getMinimumBalance() { return MIN_BALANCE; }

    @Override
    public double getAvailableBalance() {
        double avail = getBalance() - MIN_BALANCE;
        return avail > 0 ? avail : 0;
    }

    @Override
    public int withdraw(double amount) {
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        if (amount > MAX_WITHDRAW_PER_TXN) return Status.LIMIT_EXCEEDED;
        return super.withdraw(amount);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 100 / 12;
    }

    @Override
    public int addInterest() {
        if (!isActive()) return Status.ACCOUNT_CLOSED;
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        credit(calculateInterest(), Transaction.INTEREST, "Monthly interest");
        return Status.SUCCESS;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Rate: %.1f%%", INTEREST_RATE);
    }
}
