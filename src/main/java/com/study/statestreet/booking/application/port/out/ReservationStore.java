package com.study.statestreet.booking.application.port.out;

import com.study.statestreet.booking.domain.CarType;
import com.study.statestreet.booking.domain.RentalPeriod;
import com.study.statestreet.booking.domain.Reservation;

import java.util.Optional;
import java.util.UUID;

public interface ReservationStore {
    Optional<Reservation> reserve(UUID reservationId, CarType type, RentalPeriod period);
}
