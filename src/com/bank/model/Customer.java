package com.bank.model;

import com.bank.util.Validator;

public class Customer {

    private static int idCounter = 1000;

    private final int customerId;
    private String name = "NA";
    private String phone = "NA";
    private String email = "NA";
    private Address address = new Address("NA", "NA", "NA", "NA");

    public Customer(String name, String phone, String email, Address address) {
        customerId = idCounter++;
        setName(name);
        setPhone(phone);
        setEmail(email);
        setAddress(address);
    }

    public Customer(String name, String phone) {
        this(name, phone, "notprovided@gmail.com", new Address("NA", "NA", "NA", "NA"));
    }

    public Customer(int id, String name, String phone, String email, Address address) {
        customerId = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public static void syncCounter(int lastId) {
        if (lastId >= idCounter) idCounter = lastId + 1;
    }

    public int getCustomerId() { return customerId; }

    public String getName() { return name; }

    public String getPhone() { return phone; }

    public String getEmail() { return email; }

    public Address getAddress() { return address; }

    public boolean setName(String name) {
        if (!Validator.isValidName(name)) return false;
        this.name = name.trim();
        return true;
    }

    public boolean setPhone(String phone) {
        if (!Validator.isValidPhone(phone)) return false;
        this.phone = phone;
        return true;
    }

    public boolean setEmail(String email) {
        if (!Validator.isValidEmail(email)) return false;
        this.email = email;
        return true;
    }

    public boolean setAddress(Address address) {
        if (address == null) return false;
        this.address = address;
        return true;
    }

    @Override
    public String toString() {
        return "Customer " + customerId + ": " + name + " | " + phone + " | " + email + " | " + address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer other = (Customer) o;
        return customerId == other.customerId;
    }

    @Override
    public int hashCode() {
        return 31 * customerId;
    }
}
