package com.study.statestreet.booking.domain;

import java.util.Objects;
import java.util.UUID;

public record Car(UUID id, String model, CarType type) {
    public Car {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(model, "model");
        Objects.requireNonNull(type, "type");
        if (model.isBlank()) {
            throw new IllegalArgumentException("The car model must not be blank.");
        }
    }
}
