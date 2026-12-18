package com.bank.model;

public interface Reportable {

    String generateStatement();

    default void printStatement() {
        System.out.println(generateStatement());
    }
}
