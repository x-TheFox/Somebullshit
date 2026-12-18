package com.bank.model;

import com.bank.util.Status;

public class FixedDepositAccount extends Account implements InterestBearing {

    public static final double MIN_OPENING = 10000;
    public static final double INTEREST_RATE = 7.0;
    public static final double PREMATURE_PENALTY_RATE = 1.0;

    private final int tenureMonths;
    private int monthsCompleted = 0;
    private boolean matured = false;
    private double interestCredited = 0;

    public FixedDepositAccount(Customer owner, double openingBalance, int tenureMonths) {
        super(owner, openingBalance);
        this.tenureMonths = tenureMonths;
    }

    public FixedDepositAccount(int accNo, Customer owner, double balance, boolean active, boolean frozen,
                               int tenureMonths, int monthsCompleted, boolean matured, double interestCredited) {
        super(accNo, owner, balance, active, frozen);
        this.tenureMonths = tenureMonths;
        this.monthsCompleted = monthsCompleted;
        this.matured = matured;
        this.interestCredited = interestCredited;
    }

    @Override
    public String getAccountType() { return "Fixed Deposit"; }

    @Override
    public double getMinimumBalance() { return 0; }

    @Override
    public double getAvailableBalance() { return getBalance(); }

    public int getTenureMonths() { return tenureMonths; }

    public int getMonthsCompleted() { return monthsCompleted; }

    public boolean isMatured() { return matured; }

    public double getInterestCredited() { return interestCredited; }

    @Override
    public int deposit(double amount, String remark) {
        if (!isActive()) return Status.ACCOUNT_CLOSED;
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        return Status.LIMIT_EXCEEDED;
    }

    @Override
    public int withdraw(double amount) {
        if (!isActive()) return Status.ACCOUNT_CLOSED;
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        return Status.LIMIT_EXCEEDED;
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE / 100 / 12;
    }

    @Override
    public int addInterest() {
        if (!isActive()) return Status.ACCOUNT_CLOSED;
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        if (matured) return Status.INVALID_INPUT;
        double interest = calculateInterest();
        credit(interest, Transaction.INTEREST, "FD interest");
        interestCredited += interest;
        monthsCompleted++;
        if (monthsCompleted >= tenureMonths) matured = true;
        return Status.SUCCESS;
    }

    public int prematureClose() {
        if (!isActive()) return Status.ACCOUNT_CLOSED;
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        double penalty = interestCredited * PREMATURE_PENALTY_RATE / 100;
        if (penalty > 0) debit(penalty, Transaction.WITHDRAW, "Premature closure penalty");
        debit(getBalance(), Transaction.WITHDRAW, "FD premature closure payout");
        return close();
    }

    public int matureClose() {
        if (!isActive()) return Status.ACCOUNT_CLOSED;
        if (isFrozen()) return Status.ACCOUNT_FROZEN;
        if (!matured) return Status.INVALID_INPUT;
        debit(getBalance(), Transaction.WITHDRAW, "FD maturity payout");
        return close();
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Tenure: %dm | %s", tenureMonths, matured ? "Matured" : "Running");
    }
}
