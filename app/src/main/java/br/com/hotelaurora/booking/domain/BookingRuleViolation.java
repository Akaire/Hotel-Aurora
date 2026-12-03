package br.com.hotelaurora.booking.domain;

public class BookingRuleViolation extends RuntimeException {
    public BookingRuleViolation(String message) {
        super(message);
    }
}
