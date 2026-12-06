package com.study.statestreet.booking.application;

import com.study.statestreet.booking.application.port.in.CreateReservationUseCase;
import com.study.statestreet.booking.application.port.out.ReservationStore;
import com.study.statestreet.booking.domain.CarType;
import com.study.statestreet.booking.domain.RentalPeriod;
import com.study.statestreet.booking.domain.Reservation;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public final class ReservationService implements CreateReservationUseCase {
    private final ReservationStore store;
    private final Clock clock;

    public ReservationService(ReservationStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    @Override
    public Optional<Reservation> reserve(CarType type, Instant startsAt, int rentalDays) {
        Objects.requireNonNull(type, "type");
        var period = RentalPeriod.forBooking(startsAt, rentalDays, clock.instant());
        return store.reserve(UUID.randomUUID(), type, period);
    }
}
