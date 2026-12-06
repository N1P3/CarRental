package com.study.statestreet.booking.domain;

import java.util.Objects;
import java.util.UUID;

public record Reservation(UUID id, CarType carType, RentalPeriod period) {
    public Reservation {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(carType, "carType");
        Objects.requireNonNull(period, "period");
    }
}
