package com.study.statestreet.config;

import com.study.statestreet.booking.adapter.out.memory.InMemoryReservationStore;
import com.study.statestreet.booking.application.ReservationService;
import com.study.statestreet.booking.application.port.in.CreateReservationUseCase;
import com.study.statestreet.booking.application.port.out.ReservationStore;
import com.study.statestreet.booking.domain.Car;
import com.study.statestreet.booking.domain.CarType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
class ApplicationConfiguration {
    @Bean
    ReservationStore reservationStore() {
        return new InMemoryReservationStore(List.of(
                new Car(UUID.randomUUID(), "Toyota Corolla", CarType.SEDAN),
                new Car(UUID.randomUUID(), "Toyota RAV4", CarType.SUV),
                new Car(UUID.randomUUID(), "Mazda CX-5", CarType.SUV),
                new Car(UUID.randomUUID(), "Ford Transit", CarType.VAN)
        ));
    }

    @Bean
    CreateReservationUseCase reserveCar(ReservationStore store) {
        return new ReservationService(store, Clock.systemUTC());
    }
}
