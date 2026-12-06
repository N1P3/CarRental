package com.study.statestreet.booking.domain;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RentalPeriodTest {
    private static final Instant PICKUP = Instant.parse("2027-01-15T10:00:00Z");

    @Test
    void adjacentPeriodsDoNotOverlap() {
        var first = new RentalPeriod(PICKUP, 2);
        var next = new RentalPeriod(first.endsAt(), 1);
        var overlaps = new RentalPeriod(first.endsAt().minusNanos(1), 1);

        assertFalse(first.overlaps(next));
        assertFalse(next.overlaps(first));
        assertTrue(first.overlaps(overlaps));
        assertTrue(overlaps.overlaps(first));
    }

    @Test
    void rentalDayIsTwentyFourElapsedHoursAcrossDaylightSavingTime() {
        var start = OffsetDateTime.parse("2027-03-27T10:00:00+01:00").toInstant();
        var period = new RentalPeriod(start, 1);

        assertEquals(Duration.ofHours(24), Duration.between(period.startsAt(), period.endsAt()));
        assertEquals(OffsetDateTime.parse("2027-03-28T11:00:00+02:00").toInstant(), period.endsAt());
    }

    @Test
    void rejectsZeroDaysAndReturnBeforePickup() {
        assertThrows(InvalidRentalPeriodException.class, () -> new RentalPeriod(PICKUP, 0));
        assertThrows(InvalidRentalPeriodException.class, () -> new RentalPeriod(PICKUP, PICKUP.minusSeconds(1)));
    }

    @Test
    void acceptsTheLastRepresentableReturnButRejectsTheBeginningOfYear10000() {
        var pickup = Instant.parse("9999-12-30T23:59:59.999999999Z");
        var lastValid = RentalPeriod.forBooking(pickup, 1, PICKUP);
        assertEquals(Instant.parse("9999-12-31T23:59:59.999999999Z"), lastValid.endsAt());

        assertThrows(InvalidRentalPeriodException.class,
                () -> RentalPeriod.forBooking(pickup.plusNanos(1), 1, PICKUP));
    }
}
