package com.bank.model;

import com.bank.util.Status;
import com.bank.util.Validator;

public class Bank {

    public static final int MAX_ACCOUNTS_PER_CUSTOMER = 3;

    private String bankName;
    private Customer[] customers = new Customer[5];
    private int customerCount = 0;
    private Account[] accounts = new Account[5];
    private int accountCount = 0;
    private Account lastCreatedAccount = null;

    public Bank(String bankName) {
        this.bankName = Validator.isNotEmpty(bankName) ? bankName.trim() : "Java Bank";
    }

    public String getBankName() { return bankName; }

    public int getCustomerCount() { return customerCount; }

    public int getAccountCount() { return accountCount; }

    public Customer[] getCustomers() {
        Customer[] out = new Customer[customerCount];
        for (int i = 0; i < customerCount; i++) out[i] = customers[i];
        return out;
    }

    public Account[] getAccounts() {
        Account[] out = new Account[accountCount];
        for (int i = 0; i < accountCount; i++) out[i] = accounts[i];
        return out;
    }

    public int addCustomer(Customer c) {
        if (c == null) return Status.INVALID_INPUT;
        if (!Validator.isValidName(c.getName()) || !Validator.isValidPhone(c.getPhone())
                || !Validator.isValidEmail(c.getEmail())) return Status.INVALID_INPUT;
        for (int i = 0; i < customerCount; i++) {
            if (customers[i].getPhone().equals(c.getPhone())) return Status.DUPLICATE;
        }
        if (customerCount == customers.length) expandCustomers();
        customers[customerCount++] = c;
        return Status.SUCCESS;
    }

    public Customer findCustomer(int id) {
        for (int i = 0; i < customerCount; i++) {
            if (customers[i].getCustomerId() == id) return customers[i];
        }
        return null;
    }

    public Customer[] searchCustomers(String query) {
        Customer[] hits = new Customer[customerCount];
        int n = 0;
        if (query != null && !query.trim().isEmpty()) {
            String q = query.trim().toLowerCase();
            Integer id = null;
            if (q.matches("\\d{1,9}")) id = Integer.valueOf(q);
            for (int i = 0; i < customerCount; i++) {
                Customer c = customers[i];
                boolean match = (id != null && c.getCustomerId() == id)
                        || c.getName().toLowerCase().contains(q)
                        || c.getPhone().contains(q);
                if (match) hits[n++] = c;
            }
        }
        Customer[] res = new Customer[n];
        for (int i = 0; i < n; i++) res[i] = hits[i];
        return res;
    }

    public int openSavingsAccount(int customerId, double opening) {
        Customer cust = findCustomer(customerId);
        if (cust == null) return Status.CUSTOMER_NOT_FOUND;
        if (opening < SavingsAccount.MIN_BALANCE) return Status.BELOW_MIN_OPENING;
        if (countAccountsOf(customerId) >= MAX_ACCOUNTS_PER_CUSTOMER) return Status.LIMIT_EXCEEDED;
        addAccount(new SavingsAccount(cust, opening));
        return Status.SUCCESS;
    }

    public int openCurrentAccount(int customerId, double opening) {
        Customer cust = findCustomer(customerId);
        if (cust == null) return Status.CUSTOMER_NOT_FOUND;
        if (opening < CurrentAccount.MIN_OPENING) return Status.BELOW_MIN_OPENING;
        if (countAccountsOf(customerId) >= MAX_ACCOUNTS_PER_CUSTOMER) return Status.LIMIT_EXCEEDED;
        addAccount(new CurrentAccount(cust, opening));
        return Status.SUCCESS;
    }

    public int openFixedDeposit(int customerId, double opening, int tenureMonths) {
        Customer cust = findCustomer(customerId);
        if (cust == null) return Status.CUSTOMER_NOT_FOUND;
        if (tenureMonths <= 0) return Status.INVALID_INPUT;
        if (opening < FixedDepositAccount.MIN_OPENING) return Status.BELOW_MIN_OPENING;
        if (countAccountsOf(customerId) >= MAX_ACCOUNTS_PER_CUSTOMER) return Status.LIMIT_EXCEEDED;
        addAccount(new FixedDepositAccount(cust, opening, tenureMonths));
        return Status.SUCCESS;
    }

    private void addAccount(Account a) {
        if (accountCount == accounts.length) expandAccounts();
        accounts[accountCount++] = a;
        lastCreatedAccount = a;
    }

    public Account findAccount(int accNo) {
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].getAccountNumber() == accNo) return accounts[i];
        }
        return null;
    }

    public int deposit(int accNo, double amt) {
        Account acc = findAccount(accNo);
        if (acc == null) return Status.ACCOUNT_NOT_FOUND;
        return acc.deposit(amt);
    }

    public int withdraw(int accNo, double amt) {
        Account acc = findAccount(accNo);
        if (acc == null) return Status.ACCOUNT_NOT_FOUND;
        return acc.withdraw(amt);
    }

    public int transfer(int fromNo, int toNo, double amt) {
        Account from = findAccount(fromNo);
        Account to = findAccount(toNo);
        if (from == null || to == null) return Status.ACCOUNT_NOT_FOUND;
        return from.transfer(to, amt);
    }

    public int closeAccount(int accNo) {
        Account acc = findAccount(accNo);
        if (acc == null) return Status.ACCOUNT_NOT_FOUND;
        return acc.close();
    }

    public int freezeAccount(int accNo) {
        Account acc = findAccount(accNo);
        if (acc == null) return Status.ACCOUNT_NOT_FOUND;
        if (!acc.isActive()) return Status.ACCOUNT_CLOSED;
        acc.freeze();
        return Status.SUCCESS;
    }

    public int unfreezeAccount(int accNo) {
        Account acc = findAccount(accNo);
        if (acc == null) return Status.ACCOUNT_NOT_FOUND;
        if (!acc.isActive()) return Status.ACCOUNT_CLOSED;
        acc.unfreeze();
        return Status.SUCCESS;
    }

    public int countAccountsOf(int customerId) {
        int count = 0;
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].getOwner().getCustomerId() == customerId) count++;
        }
        return count;
    }

    public Account[] getAccountsOf(int customerId) {
        Account[] out = new Account[countAccountsOf(customerId)];
        int n = 0;
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].getOwner().getCustomerId() == customerId) out[n++] = accounts[i];
        }
        return out;
    }

    public Account[] interestEligible() {
        Account[] hits = new Account[accountCount];
        int n = 0;
        for (int i = 0; i < accountCount; i++) {
            Account acc = accounts[i];
            if (!acc.isActive() || !(acc instanceof InterestBearing)) continue;
            if (acc instanceof FixedDepositAccount && ((FixedDepositAccount) acc).isMatured()) continue;
            hits[n++] = acc;
        }
        Account[] res = new Account[n];
        for (int i = 0; i < n; i++) res[i] = hits[i];
        return res;
    }

    public int applyMonthlyInterest() {
        int credited = 0;
        Account[] eligible = interestEligible();
        for (int i = 0; i < eligible.length; i++) {
            InterestBearing ib = (InterestBearing) eligible[i];
            if (ib.addInterest() == Status.SUCCESS) credited++;
        }
        return credited;
    }

    public double getTotalDeposits() {
        double total = 0;
        for (int i = 0; i < accountCount; i++) {
            if (accounts[i].isActive()) total += accounts[i].getBalance();
        }
        return total;
    }

    public void displayAllAccounts() {
        System.out.println("--------------- ALL ACCOUNTS -----------------");
        if (accountCount == 0) {
            System.out.println("No accounts yet.");
            return;
        }
        System.out.printf("%-9s %-13s %-20s %12s  %-8s%n", "AccNo", "Type", "Owner", "Balance", "Status");
        for (int i = 0; i < accountCount; i++) {
            Account acc = accounts[i];
            String status = !acc.isActive() ? "Closed" : (acc.isFrozen() ? "Frozen" : "Active");
            System.out.printf("%-9d %-13s %-20s %12.2f  %-8s%n",
                    acc.getAccountNumber(), acc.getAccountType(), acc.getOwner().getName(), acc.getBalance(), status);
        }
        System.out.printf("%d account(s) listed | Total deposits: %.2f%n", accountCount, getTotalDeposits());
    }

    public void displayBankSummary() {
        System.out.println("=============== BANK SUMMARY ===============");
        int active = 0, frozen = 0, closed = 0;
        double savings = 0, current = 0, fixed = 0, overdraftUsed = 0;
        Account top = null;
        for (int i = 0; i < accountCount; i++) {
            Account acc = accounts[i];
            if (!acc.isActive()) {
                closed++;
                continue;
            }
            active++;
            if (acc.isFrozen()) frozen++;
            if (acc instanceof CurrentAccount && acc.getBalance() < 0) overdraftUsed += -acc.getBalance();
            if (top == null || acc.getBalance() > top.getBalance()) top = acc;
            if (acc instanceof SavingsAccount) savings += acc.getBalance();
            else if (acc instanceof CurrentAccount) current += acc.getBalance();
            else if (acc instanceof FixedDepositAccount) fixed += acc.getBalance();
        }
        System.out.printf("%-26s : %d%n", "Total customers", customerCount);
        System.out.printf("%-26s : %d%n", "Total accounts", accountCount);
        System.out.printf("%-26s : %d%n", "Active accounts", active);
        System.out.printf("%-26s : %d%n", "Frozen accounts", frozen);
        System.out.printf("%-26s : %d%n", "Closed accounts", closed);
        System.out.printf("%-26s : %.2f%n", "Deposits in Savings", savings);
        System.out.printf("%-26s : %.2f%n", "Deposits in Current", current);
        System.out.printf("%-26s : %.2f%n", "Deposits in Fixed Deposits", fixed);
        System.out.printf("%-26s : %.2f%n", "Total deposits", savings + current + fixed);
        System.out.printf("%-26s : %.2f%n", "Overdraft currently in use", overdraftUsed);
        if (top != null) {
            System.out.printf("%-26s : ACC %d (%s, %.2f)%n", "Highest balance account", top.getAccountNumber(), top.getOwner().getName(), top.getBalance());
        }
    }

    public Account getLastCreatedAccount() { return lastCreatedAccount; }

    public void clearAll() {
        customers = new Customer[5];
        customerCount = 0;
        accounts = new Account[5];
        accountCount = 0;
        lastCreatedAccount = null;
    }

    public void restoreCustomer(Customer c) {
        if (customerCount == customers.length) expandCustomers();
        customers[customerCount++] = c;
    }

    public void restoreAccount(Account a) {
        addAccount(a);
    }

    private void expandCustomers() {
        Customer[] bigger = new Customer[customers.length * 2];
        for (int i = 0; i < customerCount; i++) bigger[i] = customers[i];
        customers = bigger;
    }

    private void expandAccounts() {
        Account[] bigger = new Account[accounts.length * 2];
        for (int i = 0; i < accountCount; i++) bigger[i] = accounts[i];
        accounts = bigger;
    }
}
