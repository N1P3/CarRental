package com.study.statestreet.booking.adapter.in.web;

import com.study.statestreet.booking.application.port.in.CreateReservationUseCase;
import com.study.statestreet.booking.domain.CarType;
import com.study.statestreet.booking.domain.InvalidRentalPeriodException;
import com.study.statestreet.booking.domain.Reservation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
class ReservationController {
    private final CreateReservationUseCase reservations;

    ReservationController(CreateReservationUseCase reservations) {
        this.reservations = reservations;
    }

    @PostMapping(path = "/api/v1/reservations", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    Response reserve(@Valid @RequestBody Request request) {
        try {
            return reservations.reserve(request.carType(), request.startAt().toInstant(), request.rentalDays())
                    .map(Response::from)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "No car of the selected type is available for that period."));
        } catch (InvalidRentalPeriodException invalid) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, invalid.getMessage(), invalid);
        }
    }

    record Request(@NotNull CarType carType, @NotNull OffsetDateTime startAt, @NotNull @Positive Integer rentalDays) {}

    record Response(UUID reservationId, CarType carType, Instant startAt, Instant endAt) {
        static Response from(Reservation reservation) {
            return new Response(reservation.id(), reservation.carType(),
                    reservation.period().startsAt(), reservation.period().endsAt());
        }
    }
}
