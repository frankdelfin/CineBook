package com.cinebook.payment;

/**
 * CashPayment — Concrete payment via cash.
 *
 * OOP Concepts:
 * - Inheritance: extends Payment
 * - Method Overriding: overrides processPayment(), getPaymentMethod()
 * - Polymorphism: treated as Payment by the system
 */
public class CashPayment extends Payment {

    private double amountTendered;

    public CashPayment(double amount, double amountTendered) {
        super(amount);
        this.amountTendered = amountTendered;
    }

    @Override
    public boolean processPayment() {
        return amountTendered >= amount;
    }

    @Override
    public String getPaymentMethod() {
        return "Cash";
    }

    @Override
    public String getPaymentDetails() {
        double change = amountTendered - amount;
        return "Amount Tendered: ₱" + (int) amountTendered +
               "\nChange: ₱" + (int) change;
    }

    public double getChange() {
        return amountTendered - amount;
    }
}