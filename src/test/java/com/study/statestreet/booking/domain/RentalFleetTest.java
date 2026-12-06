package com.study.statestreet.booking.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RentalFleetTest {
    private static final Instant PICKUP = Instant.parse("2027-01-15T10:00:00Z");
    private static final Car FIRST_SUV = new Car(UUID.randomUUID(), "Toyota RAV4", CarType.SUV);
    private static final Car SECOND_SUV = new Car(UUID.randomUUID(), "Mazda CX-5", CarType.SUV);
    private static final Car VAN = new Car(UUID.randomUUID(), "Ford Transit", CarType.VAN);

    @Test
    void twoSuvsAllowExactlyTwoReservationsForTheSamePeriod() {
        var fleet = new RentalFleet(List.of(FIRST_SUV, VAN, SECOND_SUV));
        var period = new RentalPeriod(PICKUP, 2);

        var first = fleet.reserve(UUID.randomUUID(), CarType.SUV, period).orElseThrow();
        var second = fleet.reserve(UUID.randomUUID(), CarType.SUV, period).orElseThrow();
        var third = fleet.reserve(UUID.randomUUID(), CarType.SUV, period);

        assertEquals(CarType.SUV, first.carType());
        assertEquals(CarType.SUV, second.carType());
        assertNotEquals(first.id(), second.id());
        assertTrue(third.isEmpty());
        assertEquals(CarType.VAN, fleet.reserve(UUID.randomUUID(), CarType.VAN, period).orElseThrow().carType());
    }

    @Test
    void acceptsRequestsBasedOnPeakOccupancyAndIgnoresDisjointReservations() {
        var fleet = new RentalFleet(List.of(FIRST_SUV, SECOND_SUV));
        var disjoint = new RentalPeriod(PICKUP.minus(7, ChronoUnit.DAYS), 1);
        var dayThree = PICKUP.plus(2, ChronoUnit.DAYS);
        var dayFour = PICKUP.plus(3, ChronoUnit.DAYS);

        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, disjoint).isPresent());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, disjoint).isPresent());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, new RentalPeriod(dayFour, 1)).isPresent());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, new RentalPeriod(dayThree, 2)).isPresent());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, new RentalPeriod(PICKUP, 2)).isPresent());

        var request = new RentalPeriod(PICKUP, 3);
        var accepted = fleet.reserve(UUID.randomUUID(), CarType.SUV, request).orElseThrow();
        assertEquals(request, accepted.period());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, disjoint).isEmpty());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, new RentalPeriod(dayThree, 1)).isEmpty());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, new RentalPeriod(dayFour, 1)).isEmpty());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, new RentalPeriod(dayFour.plus(1, ChronoUnit.DAYS), 1)).isPresent());
    }

    @Test
    void capacityBecomesAvailableAtThePreviousReturnTime() {
        var fleet = new RentalFleet(List.of(FIRST_SUV));
        var morning = new RentalPeriod(PICKUP, 1);
        var nextDay = new RentalPeriod(morning.endsAt(), 2);

        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, morning).isPresent());
        assertTrue(fleet.reserve(UUID.randomUUID(), CarType.SUV, nextDay).isPresent());
    }

    @Test
    void duplicateIdentifiersCannotIncreaseFleetCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new RentalFleet(List.of(FIRST_SUV, FIRST_SUV)));
    }
}
