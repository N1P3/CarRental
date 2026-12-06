package com.study.statestreet.booking.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record RentalPeriod(Instant startsAt, Instant endsAt) {
    private static final Instant FIRST_UNSUPPORTED_RETURN = Instant.parse("+10000-01-01T00:00:00Z");

    public RentalPeriod {
        Objects.requireNonNull(startsAt, "startsAt");
        Objects.requireNonNull(endsAt, "endsAt");
        if (!startsAt.isBefore(endsAt)) {
            throw new InvalidRentalPeriodException("Return must be after pickup.");
        }
    }

    public RentalPeriod(Instant startsAt, int rentalDays) {
        this(startsAt, endAfterDays(startsAt, rentalDays));
    }

    public static RentalPeriod forBooking(Instant startsAt, int rentalDays, Instant now) {
        if (!startsAt.isAfter(now)) {
            throw new InvalidRentalPeriodException("Choose a pickup time in the future.");
        }
        var period = new RentalPeriod(startsAt, rentalDays);
        if (!period.endsAt().isBefore(FIRST_UNSUPPORTED_RETURN)) {
            throw new InvalidRentalPeriodException("Return must be in year 9999 or earlier (UTC).");
        }
        return period;
    }

    private static Instant endAfterDays(Instant startsAt, int rentalDays) {
        if (rentalDays < 1) {
            throw new InvalidRentalPeriodException("Enter at least one rental day.");
        }
        if (startsAt.isAfter(Instant.MAX.minus(rentalDays, ChronoUnit.DAYS))) {
            throw new InvalidRentalPeriodException("The return time is outside the supported range.");
        }
        return startsAt.plus(rentalDays, ChronoUnit.DAYS);
    }

    public boolean overlaps(RentalPeriod other) {
        return startsAt.isBefore(other.endsAt()) && other.startsAt().isBefore(endsAt());
    }
}
