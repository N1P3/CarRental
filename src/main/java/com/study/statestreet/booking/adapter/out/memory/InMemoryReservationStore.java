package com.study.statestreet.booking.adapter.out.memory;

import com.study.statestreet.booking.application.port.out.ReservationStore;
import com.study.statestreet.booking.domain.Car;
import com.study.statestreet.booking.domain.CarType;
import com.study.statestreet.booking.domain.RentalFleet;
import com.study.statestreet.booking.domain.RentalPeriod;
import com.study.statestreet.booking.domain.Reservation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class InMemoryReservationStore implements ReservationStore {
    private final RentalFleet fleet;

    public InMemoryReservationStore(List<Car> cars) {
        this.fleet = new RentalFleet(cars);
    }

    @Override
    public synchronized Optional<Reservation> reserve(UUID reservationId, CarType type, RentalPeriod period) {
        return fleet.reserve(reservationId, type, period);
    }
}
