package com.bank.app;

import com.bank.model.Account;
import com.bank.model.Address;
import com.bank.model.Bank;
import com.bank.model.Customer;
import com.bank.model.FixedDepositAccount;
import com.bank.model.InterestBearing;
import com.bank.model.Transaction;
import com.bank.util.BankStorage;
import com.bank.util.DemoData;
import com.bank.util.Status;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class BankApp {

    public static void main(String[] args) {
        Bank bank = new Bank("Java Bank");
        Scanner sc = new Scanner(System.in);

        for (String arg : args) {
            if (arg.equals("--demo")) {
                DemoData.loadInto(bank);
                System.out.println("Demo data loaded: " + bank.getCustomerCount() + " customers, " + bank.getAccountCount() + " accounts.");
            }
        }

        while (true) {
            System.out.println();
            System.out.println("========== JAVA BANK ==========");
            System.out.println("1. Add Customer");
            System.out.println("2. Open Savings Account");
            System.out.println("3. Open Current Account");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer");
            System.out.println("7. Show Mini Statement");
            System.out.println("8. Show All Accounts");
            System.out.println("9. Apply Monthly Interest");
            System.out.println("10. Close Account");
            System.out.println("11. Open Fixed Deposit");
            System.out.println("12. Close Fixed Deposit");
            System.out.println("13. Freeze / Unfreeze Account");
            System.out.println("14. Search Customers / Portfolio");
            System.out.println("15. Bank Analytics");
            System.out.println("16. Filter Transactions");
            System.out.println("17. Export Statement to File");
            System.out.println("18. Save Bank Data");
            System.out.println("19. Load Bank Data");
            System.out.println("20. Load Demo Data");
            System.out.println("0. Exit");

            int choice = readInt(sc, "Enter choice: ");
            switch (choice) {
                case 1: addCustomer(sc, bank); break;
                case 2: openSavings(sc, bank); break;
                case 3: openCurrent(sc, bank); break;
                case 4: deposit(sc, bank); break;
                case 5: withdraw(sc, bank); break;
                case 6: transfer(sc, bank); break;
                case 7: miniStatement(sc, bank); break;
                case 8: bank.displayAllAccounts(); break;
                case 9: applyInterest(sc, bank); break;
                case 10: closeAccount(sc, bank); break;
                case 11: openFixedDeposit(sc, bank); break;
                case 12: closeFixedDeposit(sc, bank); break;
                case 13: freezeOrUnfreeze(sc, bank); break;
                case 14: searchAndPortfolio(sc, bank); break;
                case 15: bank.displayBankSummary(); break;
                case 16: filterTransactions(sc, bank); break;
                case 17: exportMenu(sc, bank); break;
                case 18: saveData(bank); break;
                case 19: loadData(bank); break;
                case 20: loadDemo(bank); break;
                case 0:
                    System.out.println("Thank you for banking with " + bank.getBankName() + ". Goodbye.");
                    return;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
    }

    static void addCustomer(Scanner sc, Bank bank) {
        String name = readText(sc, "Name: ");
        String phone = readText(sc, "Phone (10 digits): ");
        String email = readText(sc, "Email (gmail only): ");
        String street = readText(sc, "Street: ");
        String city = readText(sc, "City: ");
        String state = readText(sc, "State: ");
        String pincode = readText(sc, "Pincode (6 digits): ");
        Customer cust = new Customer(name, phone, email, new Address(street, city, state, pincode));
        int st = bank.addCustomer(cust);
        if (st == Status.SUCCESS) System.out.println("Customer registered. ID: " + cust.getCustomerId());
        else System.out.println(Status.getMessage(st));
    }

    static void openSavings(Scanner sc, Bank bank) {
        int custId = readInt(sc, "Customer ID: ");
        double opening = readDouble(sc, "Opening balance: ");
        int st = bank.openSavingsAccount(custId, opening);
        printResult(st, bank);
    }

    static void openCurrent(Scanner sc, Bank bank) {
        int custId = readInt(sc, "Customer ID: ");
        double opening = readDouble(sc, "Opening balance: ");
        int st = bank.openCurrentAccount(custId, opening);
        printResult(st, bank);
    }

    static void deposit(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        double amt = readDouble(sc, "Amount: ");
        int st = bank.deposit(accNo, amt);
        if (st == Status.SUCCESS) System.out.printf("Deposit done. New balance: %.2f%n", bank.findAccount(accNo).getBalance());
        else System.out.println(Status.getMessage(st));
    }

    static void withdraw(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        double amt = readDouble(sc, "Amount: ");
        int st = bank.withdraw(accNo, amt);
        if (st == Status.SUCCESS) System.out.printf("Withdrawal done. New balance: %.2f%n", bank.findAccount(accNo).getBalance());
        else System.out.println(Status.getMessage(st));
    }

    static void transfer(Scanner sc, Bank bank) {
        int fromNo = readInt(sc, "From account: ");
        int toNo = readInt(sc, "To account: ");
        double amt = readDouble(sc, "Amount: ");
        int st = bank.transfer(fromNo, toNo, amt);
        if (st == Status.SUCCESS) {
            System.out.printf("Transfer done. ACC %d balance: %.2f | ACC %d balance: %.2f%n",
                    fromNo, bank.findAccount(fromNo).getBalance(), toNo, bank.findAccount(toNo).getBalance());
        } else {
            System.out.println(Status.getMessage(st));
        }
    }

    static void miniStatement(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            System.out.println(Status.getMessage(Status.ACCOUNT_NOT_FOUND));
            return;
        }
        Transaction[] txns = acc.getLastTransactions(5);
        System.out.println("-------- MINI STATEMENT: ACC " + accNo + " --------");
        if (txns.length == 0) {
            System.out.println("No transactions yet.");
            return;
        }
        printTxnHeader();
        for (Transaction t : txns) printTxnRow(t);
        System.out.println("---------------------------------------------");
        System.out.printf("Current balance: %.2f%n", acc.getBalance());
    }

    static void applyInterest(Scanner sc, Bank bank) {
        Account[] eligible = bank.interestEligible();
        if (eligible.length == 0) {
            System.out.println("No eligible interest-bearing accounts right now.");
            return;
        }
        System.out.println("--------- INTEREST PREVIEW (dry run) ---------");
        System.out.printf("%-9s %-13s %-20s %12s %12s%n", "AccNo", "Type", "Owner", "Balance", "Interest");
        double total = 0;
        for (Account acc : eligible) {
            InterestBearing ib = (InterestBearing) acc;
            double interest = ib.calculateInterest();
            total += interest;
            System.out.printf("%-9d %-13s %-20s %12.2f %12.2f%n",
                    acc.getAccountNumber(), acc.getAccountType(), acc.getOwner().getName(), acc.getBalance(), interest);
        }
        System.out.printf("Total bank payout: %.2f%n", total);
        String ans = readText(sc, "Apply interest now? (y/n): ");
        if (ans.equalsIgnoreCase("y")) {
            int n = bank.applyMonthlyInterest();
            System.out.println(n + " account(s) credited with interest.");
        } else {
            System.out.println("Cancelled. No interest applied.");
        }
    }

    static void filterTransactions(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            System.out.println(Status.getMessage(Status.ACCOUNT_NOT_FOUND));
            return;
        }
        System.out.println("Type filter: 0 All | 1 Deposit | 2 Withdraw | 3 Transfer In | 4 Transfer Out | 5 Interest");
        int type = readInt(sc, "Choose type: ");
        if (type < 0 || type > 5) {
            System.out.println(Status.getMessage(Status.INVALID_INPUT));
            return;
        }
        double min = readDouble(sc, "Minimum amount (0 for all): ");
        Transaction[] txns = acc.filterTransactions(type, min);
        System.out.println("-------- FILTERED TRANSACTIONS: ACC " + accNo + " --------");
        if (txns.length == 0) {
            System.out.println("No transactions match the filter.");
            return;
        }
        printTxnHeader();
        for (Transaction t : txns) printTxnRow(t);
        System.out.println("Total: " + txns.length + " transaction(s)");
        System.out.println("---------------------------------------------");
    }

    static void exportMenu(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            System.out.println(Status.getMessage(Status.ACCOUNT_NOT_FOUND));
            return;
        }
        String path = exportStatement(acc);
        if (path != null) System.out.println("Statement saved to " + path);
        else System.out.println("Could not write statement file.");
    }

    static String exportStatement(Account acc) {
        File dir = new File("statements");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "ACC_" + acc.getAccountNumber() + "_statement.txt");
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(out));
            pw.print(acc.generateStatement());
            pw.close();
            return out.getPath();
        } catch (IOException e) {
            return null;
        }
    }

    static void saveData(Bank bank) {
        if (BankStorage.save(bank, "data/bank_data.txt")) {
            System.out.println("Data saved to data/bank_data.txt");
        }
    }

    static void loadData(Bank bank) {
        if (BankStorage.load(bank, "data/bank_data.txt")) {
            System.out.println("Loaded " + bank.getCustomerCount() + " customers and " + bank.getAccountCount() + " accounts.");
        }
    }

    static void loadDemo(Bank bank) {
        if (bank.getCustomerCount() > 0) {
            System.out.println("Bank already has customers. Demo data loads only into an empty bank.");
            return;
        }
        DemoData.loadInto(bank);
        System.out.println("Demo data loaded: " + bank.getCustomerCount() + " customers, " + bank.getAccountCount() + " accounts.");
    }

    static void closeAccount(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        int st = bank.closeAccount(accNo);
        if (st == Status.SUCCESS) System.out.println("Account " + accNo + " closed.");
        else System.out.println(Status.getMessage(st));
    }

    static void openFixedDeposit(Scanner sc, Bank bank) {
        int custId = readInt(sc, "Customer ID: ");
        double opening = readDouble(sc, "Opening amount (min 10000): ");
        int tenure = readInt(sc, "Tenure in months (6/12/24/36): ");
        int st = bank.openFixedDeposit(custId, opening, tenure);
        printResult(st, bank);
    }

    static void closeFixedDeposit(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "FD account number: ");
        Account acc = bank.findAccount(accNo);
        if (!(acc instanceof FixedDepositAccount)) {
            System.out.println("That account is not a fixed deposit.");
            return;
        }
        FixedDepositAccount fd = (FixedDepositAccount) acc;
        System.out.printf("Tenure: %d months | Completed: %d | Interest earned so far: %.2f | Status: %s%n",
                fd.getTenureMonths(), fd.getMonthsCompleted(), fd.getInterestCredited(), fd.isMatured() ? "Matured" : "Running");
        String mode = readText(sc, "Type 'p' for premature closure, 'm' for maturity payout: ");
        int st;
        if (mode.equalsIgnoreCase("p")) st = fd.prematureClose();
        else if (mode.equalsIgnoreCase("m")) st = fd.matureClose();
        else {
            System.out.println(Status.getMessage(Status.INVALID_INPUT));
            return;
        }
        if (st == Status.SUCCESS) System.out.println("FD closed. Payout complete, balance is zero.");
        else System.out.println(Status.getMessage(st));
    }

    static void freezeOrUnfreeze(Scanner sc, Bank bank) {
        int accNo = readInt(sc, "Account number: ");
        Account acc = bank.findAccount(accNo);
        if (acc == null) {
            System.out.println(Status.getMessage(Status.ACCOUNT_NOT_FOUND));
            return;
        }
        System.out.println("Account is currently: " + (acc.isFrozen() ? "FROZEN" : "ACTIVE"));
        String mode = readText(sc, "Type 'f' to freeze, 'u' to unfreeze: ");
        int st;
        if (mode.equalsIgnoreCase("f")) st = bank.freezeAccount(accNo);
        else if (mode.equalsIgnoreCase("u")) st = bank.unfreezeAccount(accNo);
        else {
            System.out.println(Status.getMessage(Status.INVALID_INPUT));
            return;
        }
        if (st == Status.SUCCESS) System.out.println("Account is now " + (acc.isFrozen() ? "FROZEN" : "ACTIVE"));
        else System.out.println(Status.getMessage(st));
    }

    static void searchAndPortfolio(Scanner sc, Bank bank) {
        String q = readText(sc, "Search by ID, name or phone: ");
        Customer[] hits = bank.searchCustomers(q);
        if (hits.length == 0) {
            System.out.println("No matching customers.");
            return;
        }
        System.out.printf("%-8s %-22s %-12s %10s%n", "CustID", "Name", "Phone", "Accounts");
        for (Customer c : hits) {
            System.out.printf("%-8d %-22s %-12s %10d%n", c.getCustomerId(), c.getName(), c.getPhone(), bank.countAccountsOf(c.getCustomerId()));
        }
        Customer target;
        if (hits.length == 1) {
            target = hits[0];
        } else {
            int id = readInt(sc, "Enter customer ID to view portfolio: ");
            target = bank.findCustomer(id);
            if (target == null) {
                System.out.println(Status.getMessage(Status.CUSTOMER_NOT_FOUND));
                return;
            }
        }
        showPortfolio(bank, target);
    }

    static void showPortfolio(Bank bank, Customer cust) {
        System.out.println("----------- CUSTOMER PORTFOLIO -----------");
        System.out.println("Customer : " + cust.getName() + " (ID " + cust.getCustomerId() + ")");
        System.out.println("Phone    : " + cust.getPhone() + " | Email: " + cust.getEmail());
        System.out.println("Address  : " + cust.getAddress());
        Account[] accs = bank.getAccountsOf(cust.getCustomerId());
        if (accs.length == 0) {
            System.out.println("No accounts yet.");
            return;
        }
        System.out.printf("%-9s %-13s %12s  %-8s%n", "AccNo", "Type", "Balance", "Status");
        double net = 0;
        for (Account acc : accs) {
            String status = !acc.isActive() ? "Closed" : (acc.isFrozen() ? "Frozen" : "Active");
            System.out.printf("%-9d %-13s %12.2f  %-8s%n", acc.getAccountNumber(), acc.getAccountType(), acc.getBalance(), status);
            if (acc.isActive()) net += acc.getBalance();
        }
        System.out.printf("Net balance (active accounts): %.2f%n", net);
    }

    static void printResult(int st, Bank bank) {
        if (st == Status.SUCCESS) System.out.println("Account opened: " + bank.getLastCreatedAccount());
        else System.out.println(Status.getMessage(st));
    }

    static void printTxnHeader() {
        System.out.printf("%-7s %-12s %11s %13s  %-19s %s%n", "TxnID", "Type", "Amount", "Bal After", "Date & Time", "Remark");
    }

    static void printTxnRow(Transaction t) {
        System.out.printf("%-7d %-12s %11.2f %13.2f  %-19s %s%n",
                t.getTxnId(), Transaction.typeName(t.getType()), t.getAmount(), t.getBalanceAfter(), t.getTimestamp(), t.getRemark());
    }

    static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static String readText(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
