package com.study.statestreet.booking.application;

import com.study.statestreet.booking.adapter.out.memory.InMemoryReservationStore;
import com.study.statestreet.booking.domain.Car;
import com.study.statestreet.booking.domain.CarType;
import com.study.statestreet.booking.domain.InvalidRentalPeriodException;
import com.study.statestreet.booking.domain.Reservation;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservationServiceTest {
    private static final Instant NOW = Instant.parse("2027-01-14T10:00:00Z");
    private static final Instant PICKUP = NOW.plus(1, ChronoUnit.DAYS);

    private final ReservationService service = new ReservationService(
            new InMemoryReservationStore(List.of(
                    new Car(UUID.randomUUID(), "Toyota RAV4", CarType.SUV),
                    new Car(UUID.randomUUID(), "Mazda CX-5", CarType.SUV))),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void concurrentRequestsCannotBookMoreCarsThanTheFleetContains() throws Exception {
        var reservations = concurrentReservations(PICKUP, 2);

        assertEquals(2, reservations.size());
        assertEquals(2L, reservations.stream().map(Reservation::id).distinct().count());
    }

    @Test
    void concurrentRequestsRespectCapacityAcrossOverlappingPeriods() throws Exception {
        assertTrue(service.reserve(CarType.SUV, PICKUP.plus(3, ChronoUnit.DAYS), 1).isPresent());
        assertTrue(service.reserve(CarType.SUV, PICKUP.plus(2, ChronoUnit.DAYS), 2).isPresent());
        assertTrue(service.reserve(CarType.SUV, PICKUP, 1).isPresent());

        var reservations = concurrentReservations(PICKUP, 3);

        assertEquals(1, reservations.size());
        assertEquals(PICKUP.plus(3, ChronoUnit.DAYS), reservations.getFirst().period().endsAt());
    }

    private List<Reservation> concurrentReservations(Instant pickup, int rentalDays) throws Exception {
        var ready = new CountDownLatch(3);
        var start = new CountDownLatch(1);
        var attempts = new ArrayList<Future<Optional<Reservation>>>();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            try {
                for (int attempt = 0; attempt < 3; attempt++) {
                    attempts.add(executor.submit(() -> {
                        ready.countDown();
                        start.await();
                        return service.reserve(CarType.SUV, pickup, rentalDays);
                    }));
                }
                assertTrue(ready.await(5, TimeUnit.SECONDS));
            } finally {
                start.countDown();
            }

            var reservations = new ArrayList<Reservation>();
            for (var attempt : attempts) attempt.get(5, TimeUnit.SECONDS).ifPresent(reservations::add);

            return reservations;
        }
    }

    @Test
    void requiresFuturePickupUsingTheInjectedClock() {
        assertThrows(InvalidRentalPeriodException.class, () -> service.reserve(CarType.SUV, NOW, 1));
    }

    @Test
    void acceptsLongRentalsScheduledMoreThanAYearInAdvance() {
        var pickup = NOW.plus(400, ChronoUnit.DAYS);
        var reservation = service.reserve(CarType.SUV, pickup, 40).orElseThrow();
        assertEquals(pickup.plus(40, ChronoUnit.DAYS), reservation.period().endsAt());
    }
}
