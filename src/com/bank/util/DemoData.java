package com.bank.util;

import com.bank.model.Account;
import com.bank.model.Address;
import com.bank.model.Bank;
import com.bank.model.Customer;

public final class DemoData {

    private DemoData() { }

    public static void loadInto(Bank bank) {
        Customer arjun = new Customer("Arjun Mehta", "9876543210", "arjun.mehta@gmail.com", new Address("12 MG Road", "Bengaluru", "Karnataka", "560001"));
        Customer priya = new Customer("Priya Nair", "9812345678", "priya.nair@gmail.com", new Address("45 Lake View Road", "Kochi", "Kerala", "682001"));
        Customer rahul = new Customer("Rahul Sharma", "9922334455", "rahul.sharma@gmail.com", new Address("7 Park Street", "Kolkata", "West Bengal", "700016"));
        Customer sneha = new Customer("Sneha Iyer", "9900112233", "sneha.iyer@gmail.com", new Address("23 Temple Street", "Madurai", "Tamil Nadu", "625001"));
        Customer vikram = new Customer("Vikram Singh", "9765432109", "vikram.singh@gmail.com", new Address("8 Civil Lines", "Jaipur", "Rajasthan", "302006"));
        Customer meera = new Customer("Meera Krishnan", "9871230987", "meera.krishnan@gmail.com", new Address("61 Hill Road", "Pune", "Maharashtra", "411001"));

        bank.addCustomer(arjun);
        bank.addCustomer(priya);
        bank.addCustomer(rahul);
        bank.addCustomer(sneha);
        bank.addCustomer(vikram);
        bank.addCustomer(meera);

        bank.openSavingsAccount(arjun.getCustomerId(), 15000);
        Account arjunSav = bank.getLastCreatedAccount();
        bank.openCurrentAccount(arjun.getCustomerId(), 20000);
        Account arjunCur = bank.getLastCreatedAccount();
        bank.openFixedDeposit(arjun.getCustomerId(), 50000, 12);
        bank.openSavingsAccount(priya.getCustomerId(), 8000);
        Account priyaSav = bank.getLastCreatedAccount();
        bank.openCurrentAccount(rahul.getCustomerId(), 12000);
        Account rahulCur = bank.getLastCreatedAccount();
        bank.openSavingsAccount(sneha.getCustomerId(), 6000);
        Account snehaSav = bank.getLastCreatedAccount();
        bank.openFixedDeposit(sneha.getCustomerId(), 10000, 6);
        bank.openCurrentAccount(vikram.getCustomerId(), 5000);
        Account vikramCur = bank.getLastCreatedAccount();
        bank.openSavingsAccount(meera.getCustomerId(), 3000);
        Account meeraSav = bank.getLastCreatedAccount();

        bank.deposit(arjunSav.getAccountNumber(), 2500);
        bank.withdraw(arjunSav.getAccountNumber(), 1000);
        bank.deposit(arjunCur.getAccountNumber(), 5000);
        bank.withdraw(arjunCur.getAccountNumber(), 3000);
        bank.transfer(arjunCur.getAccountNumber(), priyaSav.getAccountNumber(), 1500);
        bank.deposit(priyaSav.getAccountNumber(), 700);
        bank.withdraw(rahulCur.getAccountNumber(), 15000);
        bank.deposit(rahulCur.getAccountNumber(), 2000);
        bank.transfer(snehaSav.getAccountNumber(), meeraSav.getAccountNumber(), 500);
        bank.deposit(meeraSav.getAccountNumber(), 500);
        bank.withdraw(vikramCur.getAccountNumber(), 5000);
        bank.closeAccount(vikramCur.getAccountNumber());
        bank.applyMonthlyInterest();
        bank.freezeAccount(meeraSav.getAccountNumber());
    }
}
