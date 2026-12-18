package com.bank.model;

import com.bank.util.Validator;

public class Address {

    private String street = "NA";
    private String city = "NA";
    private String state = "NA";
    private String pincode = "NA";

    public Address(String street, String city, String state, String pincode) {
        setStreet(street);
        setCity(city);
        setState(state);
        setPincode(pincode);
    }

    public String getStreet() { return street; }

    public String getCity() { return city; }

    public String getState() { return state; }

    public String getPincode() { return pincode; }

    public boolean setStreet(String s) {
        if (!Validator.isNotEmpty(s)) return false;
        street = s.trim();
        return true;
    }

    public boolean setCity(String s) {
        if (!Validator.isNotEmpty(s)) return false;
        city = s.trim();
        return true;
    }

    public boolean setState(String s) {
        if (!Validator.isNotEmpty(s)) return false;
        state = s.trim();
        return true;
    }

    public boolean setPincode(String s) {
        if (!Validator.isValidPincode(s)) return false;
        pincode = s;
        return true;
    }

    @Override
    public String toString() {
        return street + ", " + city + ", " + state + " - " + pincode;
    }
}
