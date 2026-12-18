package com.bank.util;

public final class Validator {

    private Validator() { }

    public static boolean isNotEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }

    public static boolean isValidName(String s) {
        if (s == null) return false;
        String t = s.trim();
        return t.length() >= 3 && t.length() <= 40 && t.matches("[A-Za-z ]+");
    }

    public static boolean isValidPhone(String s) {
        return s != null && s.matches("\\d{10}");
    }

    public static boolean isValidPincode(String s) {
        return s != null && s.matches("\\d{6}");
    }

    public static boolean isValidEmail(String s) {
        return s != null && s.matches("[A-Za-z0-9._%+-]+@gmail\\.com");
    }

    public static boolean isPositive(double amount) {
        return amount > 0;
    }
}
