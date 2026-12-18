package com.bank.model;

import com.bank.util.Status;
import com.bank.util.Validator;

public abstract class Account implements Reportable {

    public static final double MAX_DEPOSIT = 100000;
    protected static final int MAX_TXN = 50;

    private static int accountCounter = 100000;

    private final int accountNumber;
    private final Customer owner;
    private double balance;
    private boolean active;
    private boolean frozen;
    private final Transaction[] transactions = new Transaction[MAX_TXN];
    private int txnCount = 0;

    public Account(Customer owner, double openingBalance) {
        accountNumber = accountCounter++;
        this.owner = owner;
        balance = openingBalance;
        active = true;
        addTransaction(new Transaction(Transaction.DEPOSIT, openingBalance, balance, "Account opened"));
    }

    public Account(int accountNumber, Customer owner, double balance, boolean active, boolean frozen) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = balance;
        this.active = active;
        this.frozen = frozen;
    }

    public static void syncCounter(int lastAccNo) {
        if (lastAccNo >= accountCounter) accountCounter = lastAccNo + 1;
    }

    public abstract String getAccountType();

    public abstract double getMinimumBalance();

    public abstract double getAvailableBalance();

    public int getAccountNumber() { return accountNumber; }

    public Customer getOwner() { return owner; }

    public double getBalance() { return balance; }

    public boolean isActive() { return active; }

    public boolean isFrozen() { return frozen; }

    public void freeze() { frozen = true; }

    public void unfreeze() { frozen = false; }

    public int getTxnCount() { return txnCount; }

    public int deposit(double amount) {
        return deposit(amount, "Cash deposit");
    }

    public int deposit(double amount, String remark) {
        if (!active) return Status.ACCOUNT_CLOSED;
        if (frozen) return Status.ACCOUNT_FROZEN;
        if (!Validator.isPositive(amount)) return Status.INVALID_AMOUNT;
        if (amount > MAX_DEPOSIT) return Status.LIMIT_EXCEEDED;
        credit(amount, Transaction.DEPOSIT, remark);
        return Status.SUCCESS;
    }

    public int withdraw(double amount) {
        if (!active) return Status.ACCOUNT_CLOSED;
        if (frozen) return Status.ACCOUNT_FROZEN;
        if (!Validator.isPositive(amount)) return Status.INVALID_AMOUNT;
        if (amount > getAvailableBalance()) return Status.INSUFFICIENT_FUNDS;
        debit(amount, Transaction.WITHDRAW, "Cash withdrawal");
        return Status.SUCCESS;
    }

    public int transfer(Account target, double amount) {
        if (target == null) return Status.ACCOUNT_NOT_FOUND;
        if (target == this) return Status.SAME_ACCOUNT;
        if (!active) return Status.ACCOUNT_CLOSED;
        if (frozen) return Status.ACCOUNT_FROZEN;
        if (!target.isActive()) return Status.ACCOUNT_CLOSED;
        if (target.isFrozen()) return Status.ACCOUNT_FROZEN;
        if (!Validator.isPositive(amount)) return Status.INVALID_AMOUNT;
        if (amount > getAvailableBalance()) return Status.INSUFFICIENT_FUNDS;
        debit(amount, Transaction.TRANSFER_OUT, "Transfer to ACC " + target.accountNumber);
        target.credit(amount, Transaction.TRANSFER_IN, "Transfer from ACC " + accountNumber);
        return Status.SUCCESS;
    }

    public int close() {
        if (!active) return Status.ACCOUNT_CLOSED;
        if (balance != 0) return Status.NON_ZERO_BALANCE;
        active = false;
        return Status.SUCCESS;
    }

    protected void credit(double amount, int type, String remark) {
        balance += amount;
        addTransaction(new Transaction(type, amount, balance, remark));
    }

    protected void debit(double amount, int type, String remark) {
        balance -= amount;
        addTransaction(new Transaction(type, amount, balance, remark));
    }

    public void restoreTransaction(Transaction txn) {
        addTransaction(txn);
    }

    // shifts older entries out so only the latest MAX_TXN stay stored
    private void addTransaction(Transaction txn) {
        if (txnCount == MAX_TXN) {
            for (int i = 1; i < MAX_TXN; i++) transactions[i - 1] = transactions[i];
            txnCount--;
        }
        transactions[txnCount++] = txn;
    }

    public Transaction[] filterTransactions(int type, double minAmount) {
        Transaction[] out = new Transaction[txnCount];
        int n = 0;
        for (int i = 0; i < txnCount; i++) {
            Transaction t = transactions[i];
            if (type != 0 && t.getType() != type) continue;
            if (t.getAmount() < minAmount) continue;
            out[n++] = t;
        }
        Transaction[] res = new Transaction[n];
        for (int i = 0; i < n; i++) res[i] = out[i];
        return res;
    }

    public Transaction[] getLastTransactions(int n) {
        if (n > txnCount) n = txnCount;
        if (n < 0) n = 0;
        Transaction[] out = new Transaction[n];
        for (int i = 0; i < n; i++) out[i] = transactions[txnCount - n + i];
        return out;
    }

    @Override
    public String generateStatement() {
        StringBuilder sb = new StringBuilder();
        sb.append("=============== ACCOUNT STATEMENT ===============\n");
        sb.append(String.format("Account No : %d (%s)%n", accountNumber, getAccountType()));
        sb.append(String.format("Owner      : %s (ID %d)%n", owner.getName(), owner.getCustomerId()));
        sb.append(String.format("Status     : %s%n", statusLabel()));
        sb.append(String.format("Balance    : %.2f%n", balance));
        sb.append("-------------------------------------------------\n");
        sb.append(String.format("%-7s %-12s %11s %13s  %-19s %s%n", "TxnID", "Type", "Amount", "Bal After", "Date & Time", "Remark"));
        for (int i = 0; i < txnCount; i++) {
            Transaction t = transactions[i];
            sb.append(String.format("%-7d %-12s %11.2f %13.2f  %-19s %s%n",
                    t.getTxnId(), Transaction.typeName(t.getType()), t.getAmount(), t.getBalanceAfter(), t.getTimestamp(), t.getRemark()));
        }
        sb.append("-------------------------------------------------\n");
        sb.append(String.format("Transactions stored : %d (max %d)%n", txnCount, MAX_TXN));
        sb.append(String.format("Final balance       : %.2f%n", balance));
        return sb.toString();
    }

    private String statusLabel() {
        if (!active) return "Closed";
        return frozen ? "Active (Frozen)" : "Active";
    }

    @Override
    public String toString() {
        return String.format("ACC %d | %s | %s (ID %d) | Bal: %.2f | %s",
                accountNumber, getAccountType(), owner.getName(), owner.getCustomerId(), balance, statusLabel());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Account)) return false;
        Account other = (Account) o;
        return accountNumber == other.accountNumber;
    }

    @Override
    public int hashCode() {
        return 31 * accountNumber;
    }
}
