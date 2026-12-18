package com.bank.util;

import com.bank.model.Account;
import com.bank.model.Address;
import com.bank.model.Bank;
import com.bank.model.CurrentAccount;
import com.bank.model.Customer;
import com.bank.model.FixedDepositAccount;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public final class BankStorage {

    private BankStorage() { }

    public static boolean save(Bank bank, String path) {
        try {
            File file = new File(path);
            File dir = file.getParentFile();
            if (dir != null && !dir.exists()) dir.mkdirs();
            PrintWriter pw = new PrintWriter(new FileWriter(file));
            pw.println("BANK|" + bank.getBankName());
            pw.println("COUNTERS|" + (maxCustomerId(bank) + 1) + "|" + (maxAccountNo(bank) + 1) + "|" + (maxTxnId(bank) + 1));
            for (Customer c : bank.getCustomers()) {
                Address a = c.getAddress();
                pw.println("CUSTOMER|" + c.getCustomerId() + "|" + c.getName() + "|" + c.getPhone() + "|" + c.getEmail()
                        + "|" + a.getStreet() + "|" + a.getCity() + "|" + a.getState() + "|" + a.getPincode());
            }
            for (Account acc : bank.getAccounts()) {
                StringBuilder line = new StringBuilder();
                line.append("ACCOUNT|").append(acc.getAccountType()).append("|").append(acc.getAccountNumber())
                        .append("|").append(acc.getOwner().getCustomerId())
                        .append("|").append(acc.getBalance())
                        .append("|").append(acc.isActive())
                        .append("|").append(acc.isFrozen());
                if (acc instanceof FixedDepositAccount) {
                    FixedDepositAccount fd = (FixedDepositAccount) acc;
                    line.append("|").append(fd.getTenureMonths()).append("|").append(fd.getMonthsCompleted())
                            .append("|").append(fd.isMatured()).append("|").append(fd.getInterestCredited());
                }
                pw.println(line.toString());
                for (Transaction t : acc.getLastTransactions(acc.getTxnCount())) {
                    pw.println("TXN|" + acc.getAccountNumber() + "|" + t.getTxnId() + "|" + t.getType() + "|" + t.getAmount()
                            + "|" + t.getBalanceAfter() + "|" + t.getTimestamp() + "|" + t.getRemark());
                }
            }
            pw.close();
            return true;
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
            return false;
        }
    }

    public static boolean load(Bank bank, String path) {
        File file = new File(path);
        if (!file.exists()) {
            System.out.println("No saved data found at " + path);
            return false;
        }
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            bank.clearAll();
            String line;
            int maxCustId = 0, maxAccNo = 0, maxTxnId = 0;
            while ((line = br.readLine()) != null) {
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p[0].equals("CUSTOMER")) {
                    Address addr = new Address(p[5], p[6], p[7], p[8]);
                    Customer c = new Customer(Integer.parseInt(p[1]), p[2], p[3], p[4], addr);
                    bank.restoreCustomer(c);
                    if (c.getCustomerId() > maxCustId) maxCustId = c.getCustomerId();
                } else if (p[0].equals("ACCOUNT")) {
                    Customer owner = bank.findCustomer(Integer.parseInt(p[3]));
                    if (owner == null) continue;
                    int accNo = Integer.parseInt(p[2]);
                    double bal = Double.parseDouble(p[4]);
                    boolean act = Boolean.parseBoolean(p[5]);
                    boolean frz = Boolean.parseBoolean(p[6]);
                    Account acc;
                    if (p[1].equals("Savings")) {
                        acc = new SavingsAccount(accNo, owner, bal, act, frz);
                    } else if (p[1].equals("Current")) {
                        acc = new CurrentAccount(accNo, owner, bal, act, frz);
                    } else {
                        acc = new FixedDepositAccount(accNo, owner, bal, act, frz,
                                Integer.parseInt(p[7]), Integer.parseInt(p[8]),
                                Boolean.parseBoolean(p[9]), Double.parseDouble(p[10]));
                    }
                    bank.restoreAccount(acc);
                    if (accNo > maxAccNo) maxAccNo = accNo;
                } else if (p[0].equals("TXN")) {
                    Account acc = bank.findAccount(Integer.parseInt(p[1]));
                    if (acc == null) continue;
                    Transaction t = new Transaction(Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                            Double.parseDouble(p[4]), Double.parseDouble(p[5]), p[6], p[7]);
                    acc.restoreTransaction(t);
                    if (t.getTxnId() > maxTxnId) maxTxnId = t.getTxnId();
                }
            }
            br.close();
            // counters move past both the saved values and the stored ids so fresh objects never collide
            Customer.syncCounter(maxCustId);
            Account.syncCounter(maxAccNo);
            Transaction.syncCounter(maxTxnId);
            return true;
        } catch (IOException | NumberFormatException e) {
            System.out.println("Load failed: " + e.getMessage());
            bank.clearAll();
            return false;
        }
    }

    private static int maxCustomerId(Bank bank) {
        int max = 0;
        for (Customer c : bank.getCustomers()) {
            if (c.getCustomerId() > max) max = c.getCustomerId();
        }
        return max;
    }

    private static int maxAccountNo(Bank bank) {
        int max = 0;
        for (Account acc : bank.getAccounts()) {
            if (acc.getAccountNumber() > max) max = acc.getAccountNumber();
        }
        return max;
    }

    private static int maxTxnId(Bank bank) {
        int max = 0;
        for (Account acc : bank.getAccounts()) {
            for (Transaction t : acc.getLastTransactions(acc.getTxnCount())) {
                if (t.getTxnId() > max) max = t.getTxnId();
            }
        }
        return max;
    }
}
