package com.cinebook.enums;

public enum SeatType {
    REGULAR("Regular", 1.0),
    VIP("VIP", 1.5);

    private final String label;
    private final double multiplier;

    SeatType(String label, double multiplier) {
        this.label      = label;
        this.multiplier = multiplier;
    }

    public String getLabel()      { return label; }
    public double getMultiplier() { return multiplier; }

    public double calculatePrice(double movieBasePrice) {
        return movieBasePrice * multiplier;
    }

    @Override
    public String toString() { return label; }
}