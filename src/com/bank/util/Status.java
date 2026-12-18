package com.bank.util;

public final class Status {

    private Status() { }

    public static final int SUCCESS = 0;
    public static final int INVALID_AMOUNT = 1;
    public static final int INSUFFICIENT_FUNDS = 2;
    public static final int ACCOUNT_NOT_FOUND = 3;
    public static final int ACCOUNT_CLOSED = 4;
    public static final int BELOW_MIN_OPENING = 5;
    public static final int LIMIT_EXCEEDED = 6;
    public static final int CUSTOMER_NOT_FOUND = 7;
    public static final int SAME_ACCOUNT = 8;
    public static final int NON_ZERO_BALANCE = 9;
    public static final int DUPLICATE = 10;
    public static final int INVALID_INPUT = 11;
    public static final int ACCOUNT_FROZEN = 12;

    public static String getMessage(int code) {
        switch (code) {
            case SUCCESS:            return "Operation completed successfully";
            case INVALID_AMOUNT:     return "Amount is invalid";
            case INSUFFICIENT_FUNDS: return "Available balance is insufficient";
            case ACCOUNT_NOT_FOUND:  return "Account number does not exist";
            case ACCOUNT_CLOSED:     return "Account is inactive";
            case BELOW_MIN_OPENING:  return "Opening balance is below the required amount";
            case LIMIT_EXCEEDED:     return "A transaction or account limit was exceeded";
            case CUSTOMER_NOT_FOUND: return "Customer ID does not exist";
            case SAME_ACCOUNT:       return "Source and destination accounts are the same";
            case NON_ZERO_BALANCE:   return "Account cannot be closed while its balance is not zero";
            case DUPLICATE:          return "Customer with the same phone number already exists";
            case INVALID_INPUT:      return "Input value is invalid";
            case ACCOUNT_FROZEN:     return "Account is frozen";
            default:                 return "Unknown error";
        }
    }
}
