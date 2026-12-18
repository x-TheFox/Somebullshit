package com.bank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Transaction {

    public static final int DEPOSIT = 1;
    public static final int WITHDRAW = 2;
    public static final int TRANSFER_IN = 3;
    public static final int TRANSFER_OUT = 4;
    public static final int INTEREST = 5;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static int txnCounter = 5000;

    private final int txnId;
    private final int type;
    private final double amount;
    private final double balanceAfter;
    private final String timestamp;
    private final String remark;

    public Transaction(int type, double amount, double balanceAfter, String remark) {
        txnId = txnCounter++;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        timestamp = LocalDateTime.now().format(FORMAT);
        this.remark = (remark == null || remark.trim().isEmpty()) ? "-" : remark;
    }

    public Transaction(int txnId, int type, double amount, double balanceAfter, String timestamp, String remark) {
        this.txnId = txnId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = timestamp;
        this.remark = (remark == null || remark.trim().isEmpty()) ? "-" : remark;
    }

    public static void syncCounter(int lastId) {
        if (lastId >= txnCounter) txnCounter = lastId + 1;
    }

    public int getTxnId() { return txnId; }

    public int getType() { return type; }

    public double getAmount() { return amount; }

    public double getBalanceAfter() { return balanceAfter; }

    public String getTimestamp() { return timestamp; }

    public String getRemark() { return remark; }

    public static String typeName(int type) {
        switch (type) {
            case DEPOSIT:      return "Deposit";
            case WITHDRAW:     return "Withdraw";
            case TRANSFER_IN:  return "Transfer In";
            case TRANSFER_OUT: return "Transfer Out";
            case INTEREST:     return "Interest";
            default:           return "Unknown";
        }
    }

    @Override
    public String toString() {
        return "#" + txnId + " " + typeName(type)
                + " | " + String.format("%.2f", amount)
                + " | Bal: " + String.format("%.2f", balanceAfter)
                + " | " + timestamp + " | " + remark;
    }
}
