package com.study.statestreet.booking.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

public final class RentalFleet {
    private final Map<CarType, Integer> capacityByType = new EnumMap<>(CarType.class);
    private final Map<CarType, List<Reservation>> reservationsByType = new EnumMap<>(CarType.class);

    public RentalFleet(List<Car> cars) {
        var ids = new HashSet<UUID>();
        for (Car car : cars) {
            if (!ids.add(car.id())) {
                throw new IllegalArgumentException("Car identifiers must be unique.");
            }
            capacityByType.merge(car.type(), 1, Integer::sum);
        }
    }

    public Optional<Reservation> reserve(UUID reservationId, CarType type, RentalPeriod period) {
        var capacity = capacityByType.get(type);
        if (capacity == null) {
            return Optional.empty();
        }

        var requested = new Reservation(reservationId, type, period);
        var existingReservations = reservationsByType.computeIfAbsent(type, ignored -> new ArrayList<>());
        if (!hasCapacity(existingReservations, period, capacity)) {
            return Optional.empty();
        }

        existingReservations.add(requested);
        return Optional.of(requested);
    }

    private static boolean hasCapacity(List<Reservation> reservations, RentalPeriod requested, int capacity) {
        var changes = new TreeMap<Instant, Integer>();
        for (var reservation : reservations) {
            var existing = reservation.period();
            if (!existing.overlaps(requested)) {
                continue;
            }

            var start = existing.startsAt().isBefore(requested.startsAt()) ? requested.startsAt() : existing.startsAt();
            var end = existing.endsAt().isAfter(requested.endsAt()) ? requested.endsAt() : existing.endsAt();
            changes.merge(start, 1, Integer::sum);
            changes.merge(end, -1, Integer::sum);
        }

        int occupied = 0;
        // Apply pickups and returns at the same instant together.
        for (int delta : changes.values()) {
            occupied += delta;
            if (occupied >= capacity) {
                return false;
            }
        }
        return true;
    }
}
