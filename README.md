# StateStreet

StateStreet is a car rental simulation. A reservation specifies a car type, pickup time and number of days. A successful request guarantees a car of that type for the full rental period.

The fleet starts with one sedan, two SUVs and one van. On an empty schedule, two SUV reservations for the same period succeed and a third for that period receives HTTP `409 Conflict`. A car is available again at the exact end of its previous rental.

## Run the demo with Docker Compose

Use a Docker engine with support for Linux containers and the Compose plugin. From the repository root, start both services.

```sh
docker compose up -d --build --wait
```

Open the [booking form at http://127.0.0.1:5173](http://127.0.0.1:5173). With an empty schedule, select **SUV** and submit the same future pickup date, time and rental duration three times. The first two submissions show a confirmation. The third reports that no SUV is available for that period.

To try the API directly, send `POST /api/v1/reservations` to `http://127.0.0.1:8080` using the [API contract](docs/openapi-v1.yaml). To start only the backend, append `app` to the startup command. You can check the [backend health endpoint](http://127.0.0.1:8080/actuator/health).

Stop the demo with `docker compose down`. Reservations are stored in memory and cleared when the backend stops.

## Run the tests

Use Java 25. The backend tests run locally with the Maven Wrapper.

```sh
./mvnw test
```

On Windows use `mvnw.cmd test`. The tests cover the fleet capacity, time boundaries, concurrent reservations and the HTTP contract. To run just the scenario with two SUVs and three attempts, use `./mvnw -Dtest=RentalFleetTest test`.

## Architecture

- `booking/domain` defines cars, rental periods and the fleet. `RentalFleet` tracks fleet capacity and reservations by car type.
- `booking/application` implements the booking use case. It validates the requested period using an injected clock and calls the outbound reservation port.
- `booking/adapter/in/web` translates the HTTP request and the outcome. `booking/adapter/out/memory` checks availability and records the reservation atomically within one process.
- `config` wires the use case to the in-memory adapter and supplies the example fleet.

## Priorities and trade-offs

The main focus is the booking rule for a limited fleet. Each confirmed reservation must have a car of the requested type for the entire period, including when several requests arrive at once. The Java domain model captures the rules for period overlap and fleet capacity. The tests exercise those rules directly and check that concurrent requests respect the same capacity.

**Capacity by car type.** The fleet scans reservations of the requested type and measures occupancy throughout the requested period. Pickups and returns at the same instant count together. A request returns `409 Conflict` if all cars of that type are booked at any point in the requested period.

For example, with all times at 10:00, existing SUV bookings run from Tuesday to Thursday, Thursday to Saturday, and Friday to Saturday. A Tuesday-to-Friday request can be accepted because only one SUV is occupied at any instant before its Friday return.

**Assignment at pickup.** A confirmation reserves capacity for the selected type. A pickup workflow would assign the specific vehicle. The simulation ends at reservation confirmation.

**In-memory storage and one fleet lock.** The simulation starts with a predefined fleet and runs without a database. Reservations are cleared on restart, and each application process has its own schedule. The adapter holds one lock while checking capacity and recording the reservation. That keeps the operation atomic within one process and serializes requests even when they concern different car types.

**Elapsed rental days.** A rental day is 24 hours from pickup. Return can appear an hour earlier or later on the local clock when the rental crosses a daylight saving transition. Bookings must end by year 9999 in UTC so their timestamps fit the API's four-digit year format.
