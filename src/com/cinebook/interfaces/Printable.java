package com.cinebook.interfaces;

/**
 * Printable — Interface for objects that can generate a receipt.
 *
 * OOP Concepts:
 * - Interface: defines a contract all receipt types must follow
 * - Abstraction: hides implementation details
 * - Loose Coupling: any class can implement this
 */
public interface Printable {
    String generateReceipt();
    void printReceipt();
}