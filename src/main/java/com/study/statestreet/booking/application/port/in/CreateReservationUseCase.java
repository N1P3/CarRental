package com.study.statestreet.booking.application.port.in;

import com.study.statestreet.booking.domain.CarType;
import com.study.statestreet.booking.domain.Reservation;

import java.time.Instant;
import java.util.Optional;

public interface CreateReservationUseCase {
    Optional<Reservation> reserve(CarType type, Instant startsAt, int rentalDays);
}
