package ro.unitbv.aerosync.service;

import ro.unitbv.aerosync.domain.EmergencyFlight;
import ro.unitbv.aerosync.domain.Flight;
import ro.unitbv.aerosync.domain.FlightStatus;
import ro.unitbv.aerosync.domain.CommercialFlight;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class FlightCatalog {
    private final List<Flight> flights = new ArrayList<>();

    public void addFlight(Flight flight) {
        Objects.requireNonNull(flight, "Zborul nu poate fi null.");
        boolean exists = flights.stream()
                .anyMatch(f -> f.getFlightCode().equalsIgnoreCase(flight.getFlightCode()));
        if (exists) {
            throw new IllegalArgumentException("Există deja un zbor cu codul " + flight.getFlightCode());
        }
        flights.add(flight);
    }

    public List<Flight> getAllFlights() {
        return List.copyOf(flights);
    }

    public List<Flight> search(Predicate<Flight> criteria) {
        Objects.requireNonNull(criteria, "Criteriul de filtrare nu poate fi null.");
        return flights.stream()
                .filter(criteria)
                .toList();
    }

    public void searchAndApply(Predicate<Flight> criteria, Consumer<Flight> action) {
        Objects.requireNonNull(action, "Acțiunea Consumer nu poate fi null.");
        search(criteria).forEach(action);
    }

    public <R> List<R> searchAndMap(Predicate<Flight> criteria, Function<Flight, R> mapper) {
        Objects.requireNonNull(mapper, "Funcția de mapare nu poate fi null.");
        return search(criteria).stream()
                .map(mapper)
                .toList();
    }

    public static Predicate<Flight> byDestination(String destination) {
        return f -> f.getDestination().equalsIgnoreCase(destination);
    }

    public static Predicate<Flight> byStatus(FlightStatus status) {
        return f -> f.getStatus() == status;
    }

    public static Predicate<Flight> departingWithinHours(LocalDateTime referenceTime, int hours) {
        LocalDateTime limit = referenceTime.plusHours(hours);
        return f -> !f.getScheduledTime().isBefore(referenceTime) && !f.getScheduledTime().isAfter(limit);
    }

    public static Predicate<Flight> isEmergency() {
        return f -> f instanceof EmergencyFlight;
    }

    public static Predicate<Flight> isCommercial() {
        return f -> f instanceof CommercialFlight;
    }
}