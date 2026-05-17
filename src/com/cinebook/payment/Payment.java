package com.cinebook.payment;

/**
 * Payment — Abstract base class for all payment methods.
 *
 * OOP Concepts:
 * - Abstraction: abstract class with abstract methods
 * - Polymorphism: subclasses override processPayment()
 * - Loose Coupling: booking system depends on Payment,
 *   not on specific payment types
 */
public abstract class Payment {

    protected double amount;
    protected String referenceNumber;
    protected boolean isPaid;

    // Constructor
    public Payment(double amount) {
        this.amount = amount;
        this.isPaid = false;
        this.referenceNumber = generateReference();
    }

    // Abstract methods — subclasses MUST override these
    public abstract boolean processPayment();
    public abstract String getPaymentMethod();
    public abstract String getPaymentDetails();

    // Concrete method shared by all payment types
    public double getAmount() {
        return amount;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public boolean isPaid() {
        return isPaid;
    }

    // Generates a unique reference number
    private String generateReference() {
        return "CB-" + System.currentTimeMillis();
    }

    // Template method — defines the payment flow
    public final String executePayment() {
        if (processPayment()) {
            isPaid = true;
            return "SUCCESS";
        }
        return "FAILED";
    }

    @Override
    public String toString() {
        return getPaymentMethod() + " — ₱" + (int) amount +
               " — Ref: " + referenceNumber;
    }
}