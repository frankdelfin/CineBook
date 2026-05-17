package com.cinebook.payment;

/**
 * CardPayment — Concrete payment via credit/debit card.
 *
 * OOP Concepts:
 * - Inheritance: extends Payment
 * - Method Overriding: overrides processPayment(), getPaymentMethod()
 * - Polymorphism: treated as Payment by the system
 */
public class CardPayment extends Payment {

    private String cardNumber;
    private String cardHolder;
    private String expiryDate;

    public CardPayment(double amount, String cardNumber,
                       String cardHolder, String expiryDate) {
        super(amount);
        this.cardNumber  = cardNumber;
        this.cardHolder  = cardHolder;
        this.expiryDate  = expiryDate;
    }

    @Override
    public boolean processPayment() {
        // Validate card number (must be 16 digits)
        return cardNumber != null &&
               cardNumber.replaceAll("\\s", "").length() == 16;
    }

    @Override
    public String getPaymentMethod() {
        return "Card";
    }

    @Override
    public String getPaymentDetails() {
        String masked = "**** **** **** " +
            cardNumber.replaceAll("\\s", "")
                      .substring(12);
        return "Card: " + masked +
               "\nHolder: " + cardHolder +
               "\nExpiry: " + expiryDate;
    }
}