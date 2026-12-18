package com.bank.app;

import com.bank.model.Account;
import com.bank.model.Address;
import com.bank.model.Bank;
import com.bank.model.Customer;
import com.bank.model.FixedDepositAccount;
import com.bank.model.SavingsAccount;
import com.bank.model.Transaction;
import com.bank.util.BankStorage;
import com.bank.util.DemoData;
import com.bank.util.Status;
import com.bank.util.Validator;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Scanner;

public class BankTestRunner {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("===== BANK TEST RUNNER =====");
        testValidatorAndStatus();
        testRegistration();
        testCustomerExpansion();
        testDepositWithdrawRules();
        testTransfers();
        testRollingHistory();
        testInterest();
        testClosure();
        testAccountLimit();
        testInputHelpers();
        testFixedDeposit();
        testFreeze();
        testSearchAndPortfolio();
        testFiltering();
        testStatementExport();
        testPersistence();
        testDemoData();
        System.out.println("============================");
        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.out.println("TEST SUITE FAILED");
            System.exit(1);
        }
        System.out.println("ALL TESTS PASSED");
    }

    static void check(String label, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + label);
        } else {
            failed++;
            System.out.println("FAIL  " + label);
        }
    }

    static boolean eq(double a, double b) {
        return Math.abs(a - b) < 0.005;
    }

    static Address addr() {
        return new Address("MG Road", "Bengaluru", "Karnataka", "560001");
    }

    static Customer addCustomer(Bank bank, String name, String phone) {
        Customer c = new Customer(name, phone, name.toLowerCase().replace(" ", ".") + "@gmail.com", addr());
        bank.addCustomer(c);
        return c;
    }

    static void testValidatorAndStatus() {
        check("T01 phone with fewer than 10 digits rejected", !Validator.isValidPhone("98765"));
        check("T02 non-gmail email rejected", !Validator.isValidEmail("abc@yahoo.com"));
        check("T03 gmail email accepted", Validator.isValidEmail("rahul@gmail.com"));
        check("T03b malformed gmail rejected", !Validator.isValidEmail("@gmail.com") && !Validator.isValidEmail("rahulgmail.com"));
        check("V01 name with digits rejected", !Validator.isValidName("Rahul123"));
        check("V02 short name rejected", !Validator.isValidName("Al"));
        check("V03 pincode must be 6 digits", !Validator.isValidPincode("12345") && Validator.isValidPincode("560001"));
        check("V04 amount must be positive", !Validator.isPositive(0) && !Validator.isPositive(-1) && Validator.isPositive(10));
        check("V05 blank text rejected", !Validator.isNotEmpty("   "));
        check("V06 status codes 0-12 mapped, unknown fallback", Status.getMessage(12).equals("Account is frozen")
                && Status.getMessage(0).equals("Operation completed successfully") && Status.getMessage(99).equals("Unknown error"));
    }

    static void testRegistration() {
        Bank bank = new Bank("  ");
        check("B01 invalid bank name falls back", bank.getBankName().equals("Java Bank"));
        Customer a = addCustomer(bank, "Rahul Sharma", "9876500001");
        check("T04a valid customer accepted", bank.addCustomer(a) == Status.SUCCESS || bank.findCustomer(a.getCustomerId()) == a);
        Customer dup = new Customer("Priya Nair", "9876500001", "priya.nair@gmail.com", addr());
        check("T04 duplicate phone returns DUPLICATE", bank.addCustomer(dup) == Status.DUPLICATE);
        Customer bad = new Customer("Bad Phone", "12345", "bad@gmail.com", addr());
        check("B02 invalid customer details rejected", bank.addCustomer(bad) == Status.INVALID_INPUT);
        Customer minimal = new Customer("Two Arg User", "9876500099");
        check("B03 two-arg constructor applies default gmail", bank.addCustomer(minimal) == Status.SUCCESS && minimal.getEmail().equals("notprovided@gmail.com"));
        check("B04 findCustomer by id", bank.findCustomer(a.getCustomerId()) == a);
        check("B05 equals and hashCode follow customer id", a.equals(bank.findCustomer(a.getCustomerId())) && a.hashCode() == bank.findCustomer(a.getCustomerId()).hashCode());
        check("B06 missing customer returns null", bank.findCustomer(-1) == null);
    }

    static void testCustomerExpansion() {
        Bank bank = new Bank("Grow Bank");
        String[] names = {"Anita Rao", "Rohan Gupta", "Divya Menon", "Farhan Ali", "Gaurav Joshi", "Hema Pillai"};
        boolean allAdded = true;
        Customer first = null;
        for (int i = 0; i < names.length; i++) {
            Customer c = addCustomer(bank, names[i], String.valueOf(9800000000L + i));
            if (bank.findCustomer(c.getCustomerId()) != c) allAdded = false;
            if (i == 0) first = c;
        }
        check("T16 six customers registered, storage expanded", allAdded && bank.getCustomerCount() == 6 && bank.findCustomer(first.getCustomerId()) == first);
    }

    static void testDepositWithdrawRules() {
        Bank bank = new Bank("Test Bank");
        Customer cust = addCustomer(bank, "Kiran Kumar", "9876500010");
        check("T05 savings opening below 1000 rejected", bank.openSavingsAccount(cust.getCustomerId(), 500) == Status.BELOW_MIN_OPENING);
        check("T06 current opening below 5000 rejected", bank.openCurrentAccount(cust.getCustomerId(), 3000) == Status.BELOW_MIN_OPENING);
        check("T05b valid savings opens", bank.openSavingsAccount(cust.getCustomerId(), 5000) == Status.SUCCESS);
        Account sav = bank.getLastCreatedAccount();
        check("T07 negative deposit rejected", bank.deposit(sav.getAccountNumber(), -100) == Status.INVALID_AMOUNT);
        check("T08 deposit over 100000 rejected", bank.deposit(sav.getAccountNumber(), 150000) == Status.LIMIT_EXCEEDED);
        check("T09 savings withdrawal into min balance blocked", bank.withdraw(sav.getAccountNumber(), 4500) == Status.INSUFFICIENT_FUNDS);
        check("T10 savings withdrawal over 20000 rejected", bank.deposit(sav.getAccountNumber(), 30000) == Status.SUCCESS && bank.withdraw(sav.getAccountNumber(), 25000) == Status.LIMIT_EXCEEDED);
        check("T10b savings balance intact", eq(sav.getBalance(), 35000));
        check("T11a current account opens", bank.openCurrentAccount(cust.getCustomerId(), 5000) == Status.SUCCESS);
        Account cur = bank.getLastCreatedAccount();
        check("T11 current overdraft withdrawal to -4000 works", bank.withdraw(cur.getAccountNumber(), 9000) == Status.SUCCESS && eq(cur.getBalance(), -4000));
        check("T11b available balance includes overdraft", eq(cur.getAvailableBalance(), 1000));
        Customer c2 = addCustomer(bank, "Anita Rao", "9876500011");
        bank.openCurrentAccount(c2.getCustomerId(), 5000);
        Account cur2 = bank.getLastCreatedAccount();
        check("T12 withdrawal beyond overdraft blocked", bank.withdraw(cur2.getAccountNumber(), 11000) == Status.INSUFFICIENT_FUNDS && eq(cur2.getBalance(), 5000));
    }

    static void testTransfers() {
        Bank bank = new Bank("Test Bank");
        Customer c1 = addCustomer(bank, "Ravi Teja", "9876500020");
        Customer c2 = addCustomer(bank, "Sara Ali", "9876500021");
        bank.openCurrentAccount(c1.getCustomerId(), 5000);
        Account cur1 = bank.getLastCreatedAccount();
        bank.openCurrentAccount(c2.getCustomerId(), 8000);
        Account cur2 = bank.getLastCreatedAccount();
        check("T13 same account transfer rejected", bank.transfer(cur1.getAccountNumber(), cur1.getAccountNumber(), 500) == Status.SAME_ACCOUNT);
        check("T14a unknown target rejected", bank.transfer(cur1.getAccountNumber(), 999999, 500) == Status.ACCOUNT_NOT_FOUND);
        check("T14b unknown source rejected", bank.transfer(999999, cur1.getAccountNumber(), 500) == Status.ACCOUNT_NOT_FOUND);
        check("T14c balances unchanged after failed transfers", eq(cur1.getBalance(), 5000) && eq(cur2.getBalance(), 8000));
        check("T14d valid transfer moves money", bank.transfer(cur1.getAccountNumber(), cur2.getAccountNumber(), 1200) == Status.SUCCESS
                && eq(cur1.getBalance(), 3800) && eq(cur2.getBalance(), 9200));
        Transaction outTxn = cur1.getLastTransactions(1)[0];
        Transaction inTxn = cur2.getLastTransactions(1)[0];
        check("T14e transfer recorded on both accounts", outTxn.getType() == Transaction.TRANSFER_OUT && inTxn.getType() == Transaction.TRANSFER_IN);
    }

    static void testRollingHistory() {
        Bank bank = new Bank("Test Bank");
        Customer cust = addCustomer(bank, "Log Tester", "9876500030");
        bank.openCurrentAccount(cust.getCustomerId(), 5000);
        Account acc = bank.getLastCreatedAccount();
        for (int i = 1; i <= 51; i++) {
            bank.deposit(acc.getAccountNumber(), i);
        }
        check("T15 only latest 50 transactions retained", acc.getTxnCount() == 50);
        check("T15b oldest dropped and newest present", acc.getLastTransactions(50)[0].getAmount() == 2.0 && acc.getLastTransactions(1)[0].getAmount() == 51.0);
        Transaction probe = new Transaction(Transaction.INTEREST, 12.5, 100, "");
        check("T15c empty remark stored as dash", probe.getRemark().equals("-"));
        check("T15d txn id counter active", probe.getTxnId() > 0);
    }

    static void testInterest() {
        Bank bank = new Bank("Test Bank");
        Customer c1 = addCustomer(bank, "Interest One", "9876500040");
        Customer c2 = addCustomer(bank, "Interest Two", "9876500041");
        bank.openSavingsAccount(c1.getCustomerId(), 5000);
        Account sav1 = bank.getLastCreatedAccount();
        bank.openSavingsAccount(c1.getCustomerId(), 3000);
        Account sav2 = bank.getLastCreatedAccount();
        bank.openCurrentAccount(c2.getCustomerId(), 8000);
        Account cur = bank.getLastCreatedAccount();
        bank.freezeAccount(sav2.getAccountNumber());
        int credited = bank.applyMonthlyInterest();
        check("T17 only active savings credited", credited == 1);
        check("T17b active savings balance grew", eq(sav1.getBalance(), 5000 + 5000 * SavingsAccount.INTEREST_RATE / 100 / 12));
        check("T17c frozen savings untouched", eq(sav2.getBalance(), 3000));
        check("T17d current account untouched", eq(cur.getBalance(), 8000));
        Transaction iTxn = sav1.getLastTransactions(1)[0];
        check("T17e interest txn recorded", iTxn.getType() == Transaction.INTEREST);
    }

    static void testClosure() {
        Bank bank = new Bank("Test Bank");
        Customer c1 = addCustomer(bank, "Close One", "9876500050");
        Customer c2 = addCustomer(bank, "Close Two", "9876500051");
        bank.openSavingsAccount(c1.getCustomerId(), 5000);
        Account sav = bank.getLastCreatedAccount();
        bank.openCurrentAccount(c2.getCustomerId(), 5000);
        Account cur = bank.getLastCreatedAccount();
        check("T18 close non-zero balance rejected", bank.closeAccount(sav.getAccountNumber()) == Status.NON_ZERO_BALANCE);
        check("T22a zero-balance current closes", bank.withdraw(cur.getAccountNumber(), 5000) == Status.SUCCESS && bank.closeAccount(cur.getAccountNumber()) == Status.SUCCESS);
        check("T22b closed account inactive", !bank.findAccount(cur.getAccountNumber()).isActive());
        check("T21 deposit into closed rejected", bank.deposit(cur.getAccountNumber(), 100) == Status.ACCOUNT_CLOSED);
        check("T21b withdraw from closed rejected", bank.withdraw(cur.getAccountNumber(), 100) == Status.ACCOUNT_CLOSED);
    }

    static void testAccountLimit() {
        Bank bank = new Bank("Test Bank");
        Customer cust = addCustomer(bank, "Limit User", "9876500060");
        bank.openSavingsAccount(cust.getCustomerId(), 2000);
        bank.openCurrentAccount(cust.getCustomerId(), 5000);
        bank.openFixedDeposit(cust.getCustomerId(), 10000, 6);
        check("T19 fourth account rejected", bank.openSavingsAccount(cust.getCustomerId(), 2000) == Status.LIMIT_EXCEEDED);
        check("T19b account count capped at 3", bank.countAccountsOf(cust.getCustomerId()) == 3);
    }

    static void testInputHelpers() {
        check("T20a readInt reprompts until valid", BankApp.readInt(new Scanner("abc\n7\n"), "n: ") == 7);
        check("T20b readDouble reprompts until valid", eq(BankApp.readDouble(new Scanner("1.5.5\n42.5\n"), "a: "), 42.5));
        check("T20c readText trims input", BankApp.readText(new Scanner("  hello  \n"), "t: ").equals("hello"));
    }

    static void testFixedDeposit() {
        Bank bank = new Bank("Test Bank");
        Customer cust = addCustomer(bank, "FD User", "9876500070");
        check("E01 fd below minimum rejected", bank.openFixedDeposit(cust.getCustomerId(), 5000, 12) == Status.BELOW_MIN_OPENING);
        check("E02 fd with invalid tenure rejected", bank.openFixedDeposit(cust.getCustomerId(), 20000, 0) == Status.INVALID_INPUT);
        check("E03 fd opens", bank.openFixedDeposit(cust.getCustomerId(), 10000, 12) == Status.SUCCESS);
        FixedDepositAccount fd = (FixedDepositAccount) bank.getLastCreatedAccount();
        check("E04 fd rejects deposits", bank.deposit(fd.getAccountNumber(), 1000) == Status.LIMIT_EXCEEDED);
        check("E05 fd rejects withdrawals", bank.withdraw(fd.getAccountNumber(), 1000) == Status.LIMIT_EXCEEDED);
        double before = fd.getBalance();
        int credited = bank.applyMonthlyInterest();
        check("E06 fd receives monthly interest", credited == 1 && eq(fd.getBalance(), before + before * FixedDepositAccount.INTEREST_RATE / 100 / 12));
        double interestSoFar = fd.getInterestCredited();
        check("E07 premature closure succeeds", fd.prematureClose() == Status.SUCCESS);
        check("E08 fd closed with zero balance", !fd.isActive() && eq(fd.getBalance(), 0));
        double penalty = 0;
        for (Transaction t : fd.getLastTransactions(fd.getTxnCount())) {
            if (t.getRemark().contains("penalty")) penalty = t.getAmount();
        }
        check("E09 penalty equals 1% of interest earned", penalty > 0 && eq(penalty, interestSoFar * FixedDepositAccount.PREMATURE_PENALTY_RATE / 100));
        check("E10a second fd opens", bank.openFixedDeposit(cust.getCustomerId(), 10000, 1) == Status.SUCCESS);
        FixedDepositAccount fd2 = (FixedDepositAccount) bank.getLastCreatedAccount();
        bank.applyMonthlyInterest();
        check("E10 fd matures after tenure", fd2.isMatured());
        check("E10b matured fd earns no more interest", fd2.addInterest() == Status.INVALID_INPUT);
        check("E11 maturity payout closes fd", fd2.matureClose() == Status.SUCCESS && !fd2.isActive() && eq(fd2.getBalance(), 0));
    }

    static void testFreeze() {
        Bank bank = new Bank("Test Bank");
        Customer c1 = addCustomer(bank, "Freeze One", "9876500080");
        Customer c2 = addCustomer(bank, "Freeze Two", "9876500081");
        bank.openSavingsAccount(c1.getCustomerId(), 5000);
        Account sav = bank.getLastCreatedAccount();
        bank.openCurrentAccount(c2.getCustomerId(), 8000);
        Account cur = bank.getLastCreatedAccount();
        check("F01 freeze succeeds", bank.freezeAccount(sav.getAccountNumber()) == Status.SUCCESS);
        check("F02 frozen deposit blocked", bank.deposit(sav.getAccountNumber(), 100) == Status.ACCOUNT_FROZEN);
        check("F03 frozen withdraw blocked", bank.withdraw(sav.getAccountNumber(), 100) == Status.ACCOUNT_FROZEN);
        check("F04 frozen interest blocked", bank.applyMonthlyInterest() == 0 && eq(sav.getBalance(), 5000));
        check("F05 transfer out of frozen blocked", bank.transfer(sav.getAccountNumber(), cur.getAccountNumber(), 100) == Status.ACCOUNT_FROZEN);
        check("F06 transfer into frozen blocked", bank.transfer(cur.getAccountNumber(), sav.getAccountNumber(), 100) == Status.ACCOUNT_FROZEN);
        check("F07 unfreeze works", bank.unfreezeAccount(sav.getAccountNumber()) == Status.SUCCESS);
        check("F08 deposit works after unfreeze", bank.deposit(sav.getAccountNumber(), 100) == Status.SUCCESS && eq(sav.getBalance(), 5100));
        check("F09 freeze unknown account", bank.freezeAccount(999999) == Status.ACCOUNT_NOT_FOUND);
    }

    static void testSearchAndPortfolio() {
        Bank bank = new Bank("Test Bank");
        Customer arjun = addCustomer(bank, "Arjun Mehta", "9876500050");
        addCustomer(bank, "Priya Nair", "9876500051");
        addCustomer(bank, "Arjun Das", "9876500052");
        bank.openSavingsAccount(arjun.getCustomerId(), 15000);
        bank.openCurrentAccount(arjun.getCustomerId(), 20000);
        check("S01 search by exact id", bank.searchCustomers(String.valueOf(arjun.getCustomerId())).length == 1
                && bank.searchCustomers(String.valueOf(arjun.getCustomerId()))[0] == arjun);
        check("S02 case-insensitive partial name", bank.searchCustomers("priya").length == 1);
        check("S03 partial name matches several", bank.searchCustomers("arjun").length == 2);
        check("S04 search by phone fragment", bank.searchCustomers("00051").length == 1);
        check("S05 no match returns empty", bank.searchCustomers("zzz").length == 0);
        check("S06 blank query returns empty", bank.searchCustomers("  ").length == 0);
        Account[] accs = bank.getAccountsOf(arjun.getCustomerId());
        check("P01 portfolio lists owned accounts", accs.length == 2);
        double net = 0;
        for (Account acc : accs) {
            if (acc.isActive()) net += acc.getBalance();
        }
        check("P02 combined net balance correct", eq(net, 35000));
        check("P03 countAccountsOf matches", bank.countAccountsOf(arjun.getCustomerId()) == 2);
        check("P04 total deposits sums active accounts", eq(bank.getTotalDeposits(), 35000));
    }

    static void testFiltering() {
        Bank bank = new Bank("Test Bank");
        Customer cust = addCustomer(bank, "Filter User", "9876500090");
        bank.openSavingsAccount(cust.getCustomerId(), 5000);
        Account acc = bank.getLastCreatedAccount();
        bank.deposit(acc.getAccountNumber(), 200);
        bank.withdraw(acc.getAccountNumber(), 50);
        bank.deposit(acc.getAccountNumber(), 300);
        bank.applyMonthlyInterest();
        check("X01 deposit filter includes opening and deposits", acc.filterTransactions(Transaction.DEPOSIT, 0).length == 3);
        check("X02 withdraw filter", acc.filterTransactions(Transaction.WITHDRAW, 0).length == 1);
        Transaction[] interest = acc.filterTransactions(Transaction.INTEREST, 0);
        check("X03 interest filter", interest.length == 1 && interest[0].getType() == Transaction.INTEREST);
        check("X04 min amount filter keeps big txns only", acc.filterTransactions(0, 250).length == 2);
        check("X05 combined filter all", acc.filterTransactions(0, 0).length == 5);
    }

    static void testStatementExport() {
        Bank bank = new Bank("Test Bank");
        Customer cust = addCustomer(bank, "Export User", "9876500091");
        bank.openSavingsAccount(cust.getCustomerId(), 5000);
        Account acc = bank.getLastCreatedAccount();
        bank.deposit(acc.getAccountNumber(), 500);
        String path = BankApp.exportStatement(acc);
        File f = path == null ? null : new File(path);
        check("E12 statement file written", f != null && f.exists() && f.length() > 0);
        boolean hasAcc = false;
        boolean hasBal = false;
        if (f != null && f.exists()) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(f));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\n");
                br.close();
                hasAcc = sb.toString().contains(String.valueOf(acc.getAccountNumber()));
                hasBal = sb.toString().contains("Final balance");
            } catch (Exception e) {
                hasAcc = false;
            }
        }
        check("E13 statement content includes account and balance", hasAcc && hasBal);
    }

    static void testPersistence() {
        Bank bank = new Bank("Persist Bank");
        Customer c = addCustomer(bank, "Dev Patel", "9876500092");
        bank.openSavingsAccount(c.getCustomerId(), 5000);
        Account sav = bank.getLastCreatedAccount();
        bank.deposit(sav.getAccountNumber(), 250);
        bank.openFixedDeposit(c.getCustomerId(), 10000, 6);
        Account fd = bank.getLastCreatedAccount();
        bank.applyMonthlyInterest();
        bank.freezeAccount(sav.getAccountNumber());
        int custId = c.getCustomerId();
        int savNo = sav.getAccountNumber();
        int fdNo = fd.getAccountNumber();
        double savBal = sav.getBalance();
        double fdBal = fd.getBalance();
        int savTxns = sav.getTxnCount();
        check("L01 save returns success", BankStorage.save(bank, "data/test_roundtrip.txt"));
        Bank loaded = new Bank("Reloaded");
        check("L02 load returns success", BankStorage.load(loaded, "data/test_roundtrip.txt"));
        Customer lc = loaded.findCustomer(custId);
        check("L03 customer restored with id and address", lc != null && lc.getName().equals("Dev Patel") && lc.getAddress().getCity().equals("Bengaluru"));
        Account lsav = loaded.findAccount(savNo);
        check("L04 savings restored with balance, frozen flag and history", lsav != null && eq(lsav.getBalance(), savBal) && lsav.isFrozen() && lsav.getTxnCount() == savTxns);
        Account lfd = loaded.findAccount(fdNo);
        check("L05 fixed deposit restored with tenure", lfd instanceof FixedDepositAccount && eq(lfd.getBalance(), fdBal)
                && ((FixedDepositAccount) lfd).getTenureMonths() == 6 && ((FixedDepositAccount) lfd).getMonthsCompleted() == 1);
        Customer fresh = new Customer("New Person", "9876500093", "new.person@gmail.com", addr());
        loaded.addCustomer(fresh);
        check("L06 no id collisions after load", fresh.getCustomerId() != custId && loaded.findCustomer(fresh.getCustomerId()) == fresh);
        loaded.unfreezeAccount(savNo);
        check("L07 restored account remains usable", loaded.deposit(savNo, 100) == Status.SUCCESS);
        check("L08 history continues after load", lsav.getTxnCount() == savTxns + 1);
    }

    static void testDemoData() {
        Bank bank = new Bank("Demo Bank");
        DemoData.loadInto(bank);
        check("D01 demo loads 6 customers", bank.getCustomerCount() == 6);
        check("D02 demo loads 9 accounts", bank.getAccountCount() == 9);
        int closed = 0;
        int frozen = 0;
        boolean overdraft = false;
        boolean interestTxn = false;
        for (Account acc : bank.getAccounts()) {
            if (!acc.isActive()) closed++;
            if (acc.isFrozen()) frozen++;
            if (acc.getBalance() < 0) overdraft = true;
            for (Transaction t : acc.getLastTransactions(acc.getTxnCount())) {
                if (t.getType() == Transaction.INTEREST) interestTxn = true;
            }
        }
        check("D03 demo includes closed account", closed == 1);
        check("D04 demo includes frozen account", frozen == 1);
        check("D05 demo includes overdraft in use", overdraft);
        check("D06 demo includes interest transactions", interestTxn);
    }
}
