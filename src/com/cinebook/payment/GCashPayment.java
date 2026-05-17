package com.cinebook.payment;

/**
 * GCashPayment — Concrete payment via GCash mobile wallet.
 *
 * OOP Concepts:
 * - Inheritance: extends Payment
 * - Method Overriding: overrides processPayment(), getPaymentMethod()
 * - Polymorphism: treated as Payment by the system
 */
public class GCashPayment extends Payment {

    private String mobileNumber;
    private String gcashPin;

    public GCashPayment(double amount, String mobileNumber, String gcashPin) {
        super(amount);
        this.mobileNumber = mobileNumber;
        this.gcashPin     = gcashPin;
    }

    @Override
    public boolean processPayment() {
        // Validate PH mobile number (11 digits starting with 09)
        return mobileNumber != null &&
               mobileNumber.matches("09\\d{9}") &&
               gcashPin != null &&
               gcashPin.length() == 4;
    }

    @Override
    public String getPaymentMethod() {
        return "GCash";
    }

    @Override
    public String getPaymentDetails() {
        String masked = mobileNumber.substring(0, 4) + "*****" +
                        mobileNumber.substring(9);
        return "GCash Number: " + masked +
               "\nStatus: Payment Sent";
    }
}