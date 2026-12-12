package ro.unitbv.aerosync.service.analytics;

import ro.unitbv.aerosync.domain.CommercialFlight;
import ro.unitbv.aerosync.domain.Flight;
import ro.unitbv.aerosync.domain.FlightStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class AirportAnalyticsService {

    public record DestinationStat(String destination, long flightCount) {}

    public Map<String, Double> averageDelayByAirline(List<Flight> flights) {
        Objects.requireNonNull(flights);
        return flights.stream()
                .collect(Collectors.groupingBy(
                        this::extractAirlineCode,
                        Collectors.averagingInt(Flight::getDelayMinutes)
                ));
    }

    public int totalBoardedPassengersOnActiveFlights(List<Flight> flights) {
        Objects.requireNonNull(flights);
        return flights.stream()
                .filter(f -> f.getStatus() != FlightStatus.CANCELLED && f.getStatus() != FlightStatus.DEPARTED)
                .filter(CommercialFlight.class::isInstance)
                .map(CommercialFlight.class::cast)
                .mapToInt(CommercialFlight::getBoardedCount)
                .sum();
    }

    public Map<FlightStatus, List<Flight>> groupFlightsByStatus(List<Flight> flights) {
        Objects.requireNonNull(flights);
        return flights.stream()
                .collect(Collectors.groupingBy(Flight::getStatus));
    }

    public List<DestinationStat> top3Destinations(List<Flight> flights) {
        Objects.requireNonNull(flights);
        return flights.stream()
                .collect(Collectors.groupingBy(Flight::getDestination, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new DestinationStat(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(DestinationStat::flightCount).reversed()
                        .thenComparing(DestinationStat::destination))
                .limit(3)
                .toList();
    }

    public String generateExecutiveReport(List<Flight> flights) {
        StringBuilder sb = new StringBuilder("=== RAPORT STATISTIC AEROSYNC ===\n");
        sb.append("Total pasageri îmbarcați pe curse active: ")
                .append(totalBoardedPassengersOnActiveFlights(flights)).append("\n\n");

        sb.append("Întârziere medie per companie (minute):\n");
        averageDelayByAirline(flights).forEach((airline, avg) ->
                sb.append(String.format("  - %s: %.1f min%n", airline, avg)));

        sb.append("\nZboruri grupate după stare:\n");
        groupFlightsByStatus(flights).forEach((status, list) ->
                sb.append(String.format("  - %s: %d zboruri%n", status, list.size())));

        sb.append("\nTop 3 destinații:\n");
        top3Destinations(flights).forEach(stat ->
                sb.append(String.format("  - %s: %d zboruri%n", stat.destination(), stat.flightCount())));

        return sb.toString();
    }

    private String extractAirlineCode(Flight flight) {
        String code = flight.getFlightCode();
        String prefix = code.replaceAll("\\d.*$", "");
        return prefix.isBlank() ? code : prefix;
    }
}