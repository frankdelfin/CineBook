package com.cinebook.model;

import com.cinebook.interfaces.Printable;
import com.cinebook.payment.Payment;
import java.util.List;

/**
 * Receipt — Represents a booking receipt.
 *
 * OOP Concepts:
 * - Implements Printable interface
 * - Composition: composed of Booking, Payment, Seat data
 * - Encapsulation: private fields with getters
 */
public class Receipt implements Printable {

    private String customerName;
    private Movie movie;
    private Schedule schedule;
    private List<Seat> seats;
    private Payment payment;
    private String bookingDate;
    private String referenceNumber;

    public Receipt(String customerName, Movie movie, Schedule schedule,
                   List<Seat> seats, Payment payment, String bookingDate) {
        this.customerName    = customerName;
        this.movie           = movie;
        this.schedule        = schedule;
        this.seats           = seats;
        this.payment         = payment;
        this.bookingDate     = bookingDate;
        this.referenceNumber = payment.getReferenceNumber();
    }

    // Getters
    public String    getCustomerName()    { return customerName; }
    public Movie     getMovie()           { return movie; }
    public Schedule  getSchedule()        { return schedule; }
    public List<Seat> getSeats()          { return seats; }
    public Payment   getPayment()         { return payment; }
    public String    getBookingDate()     { return bookingDate; }
    public String    getReferenceNumber() { return referenceNumber; }

    @Override
    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════╗\n");
        sb.append("║           🎬 CineBook Receipt          ║\n");
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("║ Ref No : %-28s║\n", referenceNumber));
        sb.append(String.format("║ Date   : %-28s║\n", bookingDate));
        sb.append(String.format("║ Name   : %-28s║\n", customerName));
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("║ Movie  : %-28s║\n", movie.getTitle()));
        sb.append(String.format("║ Room   : %-28s║\n", schedule.getRoom()));
        sb.append(String.format("║ Date   : %-28s║\n", schedule.getShowDate()));
        sb.append(String.format("║ Time   : %-28s║\n", schedule.getShowTime()));
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append("║ SEATS                                ║\n");
        for (Seat seat : seats) {
            String seatLine = seat.getSeatNumber() +
                " (" + seat.getSeatType().getLabel() + ")" +
               "— P" + (int) seat.getSeatType().calculatePrice(movie.getPrice());
            sb.append(String.format("║  • %-34s║\n", seatLine));
        }
        sb.append("╠══════════════════════════════════════╣\n");
        sb.append(String.format("║ Payment: %-28s║\n", payment.getPaymentMethod()));
        sb.append(String.format("║ Total  : P%-27s║\n", (int) payment.getAmount()));
        sb.append("╚══════════════════════════════════════╝\n");
        sb.append("      Thank you for choosing CineBook!\n");
        return sb.toString();
    }

    @Override
    public void printReceipt() {
        System.out.println(generateReceipt());
    }
}