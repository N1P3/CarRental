package com.study.statestreet;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingApiTests {
    private static final String RESERVATIONS = "/api/v1/reservations";

    @Autowired
    private MockMvc mvc;

    @Test
    void confirmsTwoReservationsByTypeAndRejectsTheThirdBooking() throws Exception {
        var start = Instant.now().plus(3, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        var first = reserve("SUV", start, "2").andExpect(status().isCreated())
                .andExpect(jsonPath("$.carType").value("SUV"))
                .andExpect(jsonPath("$.startAt").value(start.toString()))
                .andExpect(jsonPath("$.endAt").value(start.plus(2, ChronoUnit.DAYS).toString()))
                .andExpect(jsonPath("$.carId").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.model").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        var second = reserve("SUV", start, "2").andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertNotEquals(JsonPath.<String>read(first, "$.reservationId"), JsonPath.<String>read(second, "$.reservationId"));
        reserve("SUV", start, "2").andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("No car of the selected type is available for that period."));
        reserve("VAN", start, "2").andExpect(status().isCreated());
    }

    @Test
    void rejectsInvalidInputsBeforeAllocatingACar() throws Exception {
        var tomorrow = Instant.now().plus(1, ChronoUnit.DAYS);
        reserve("SEDAN", tomorrow, "0").andExpect(status().isBadRequest());
        reserve("SEDAN", tomorrow, "1.5").andExpect(status().isBadRequest());
        reserve("SEDAN", tomorrow, "\"1\"").andExpect(status().isBadRequest());
        reserve("SEDAN", tomorrow.minus(2, ChronoUnit.DAYS), "1").andExpect(status().isUnprocessableEntity());
        reserve("TRUCK", tomorrow, "1").andExpect(status().isBadRequest());
        reserve("SEDAN", tomorrow, "1").andExpect(status().isCreated());
    }

    @Test
    void reservesForMoreThanThirtyDaysWithPickupMoreThanAYearAway() throws Exception {
        var pickup = Instant.now().plus(400, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        reserve("SUV", pickup, "40").andExpect(status().isCreated())
                .andExpect(jsonPath("$.startAt").value(pickup.toString()))
                .andExpect(jsonPath("$.endAt").value(pickup.plus(40, ChronoUnit.DAYS).toString()));
    }

    @Test
    void rejectsReturnInYear10000BeforeConsumingCapacity() throws Exception {
        var pickup = Instant.parse("9999-12-30T23:59:59Z");
        reserve("VAN", pickup, "2").andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("Return must be in year 9999 or earlier (UTC)."));

        reserve("VAN", pickup, "1").andExpect(status().isCreated())
                .andExpect(jsonPath("$.endAt").value("9999-12-31T23:59:59Z"));
    }

    private ResultActions reserve(String carType, Instant start, String daysJson) throws Exception {
        return mvc.perform(post(RESERVATIONS).contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_PROBLEM_JSON, MediaType.APPLICATION_JSON)
                .content("""
                        {"carType":"%s","startAt":"%s","rentalDays":%s}
                        """.formatted(carType, start, daysJson)));
    }
}
