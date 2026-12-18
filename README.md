# Bank Management System (Core Java)

A console banking application written in plain Core Java. It manages customers and their
savings, current and fixed deposit accounts, with deposits, withdrawals, transfers, monthly
interest, statements, account freeze, analytics and file based save/load.
No external libraries or build tools are needed, only the JDK.

## Project structure

```
BankProject/
└── src/com/bank/
    ├── util/   Status, Validator, BankStorage, DemoData
    ├── model/  Reportable, InterestBearing, Address, Customer, Transaction,
    │           Account, SavingsAccount, CurrentAccount, FixedDepositAccount, Bank
    └── app/    BankApp (console menu), BankTestRunner (automated tests)
```

## Build and run (Java 17+)

Run these from the `BankProject` folder:

```bash
javac -d out src/com/bank/util/*.java src/com/bank/model/*.java src/com/bank/app/*.java

java -cp out com.bank.app.BankApp            # console app
java -cp out com.bank.app.BankApp --demo     # app preloaded with sample data
java -cp out com.bank.app.BankTestRunner     # automated test suite
```

On Windows the same commands work with backslash paths in `javac`.

## Rules at a glance

| Rule | Value |
| --- | --- |
| Savings min opening / min balance | 1000 |
| Savings annual interest | 4% |
| Savings max withdrawal per transaction | 20000 |
| Current min opening | 5000 |
| Current overdraft limit | 5000 |
| Fixed deposit min opening | 10000 |
| FD annual interest | 7% |
| FD premature closure penalty (on interest earned) | 1% |
| Max accounts per customer | 3 |
| Max single deposit | 100000 |
| Transaction history retained | latest 50 |

## Menu

Options 1-10 are the core operations from the project spec (add customer, open savings /
current account, deposit, withdraw, transfer, mini statement, all accounts, apply interest,
close account) and 0 exits. Option 9 shows a dry-run interest preview with the total payout
and asks for confirmation before crediting anything.

Extended features:

| Option | Feature |
| ---- | --- |
| 11 | Open Fixed Deposit (6/12/24/36 month tenures) |
| 12 | Close Fixed Deposit: premature with 1% penalty on interest, or maturity payout |
| 13 | Freeze / Unfreeze an account (frozen accounts block deposits, withdrawals, transfers, interest) |
| 14 | Search customers by ID, name or phone, then view a full portfolio with net balance |
| 15 | Bank analytics: customer/account counts, deposits by type, overdraft in use, top account |
| 16 | Filter an account's transactions by type or minimum amount |
| 17 | Export a statement to `statements/ACC_<number>_statement.txt` |
| 18 | Save all bank data to `data/bank_data.txt` |
| 19 | Load bank data back from the file (ID counters continue without collisions) |
| 20 | Load demo data into an empty bank |

## Files created at runtime

- `data/bank_data.txt` - save/load snapshot (options 18/19)
- `statements/ACC_<number>_statement.txt` - exported statements (option 17)
- `out/` - compiled classes

All three are git ignored.
