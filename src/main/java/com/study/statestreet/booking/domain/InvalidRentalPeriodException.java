package com.study.statestreet.booking.domain;

public final class InvalidRentalPeriodException extends IllegalArgumentException {
    public InvalidRentalPeriodException(String message) {
        super(message);
    }
}
