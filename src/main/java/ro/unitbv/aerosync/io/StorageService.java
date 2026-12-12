package ro.unitbv.aerosync.io;

import ro.unitbv.aerosync.domain.CargoFlight;
import ro.unitbv.aerosync.domain.CommercialFlight;
import ro.unitbv.aerosync.domain.EmergencyFlight;
import ro.unitbv.aerosync.domain.Flight;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class StorageService {

    public void saveSnapshot(List<Flight> flights, Path filePath) throws IOException {
        Objects.requireNonNull(flights, "Lista de zboruri nu poate fi null.");
        Objects.requireNonNull(filePath, "Calea fișierului nu poate fi null.");

        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(filePath))) {
            oos.writeObject(new ArrayList<>(flights));
        }
    }

    @SuppressWarnings("unchecked")
    public List<Flight> loadSnapshot(Path filePath) throws IOException, ClassNotFoundException {
        Objects.requireNonNull(filePath, "Calea fișierului nu poate fi null.");
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(filePath))) {
            return (List<Flight>) ois.readObject();
        }
    }

    public void exportFlightsToCsv(List<Flight> flights, Path csvPath) throws IOException {
        Objects.requireNonNull(flights, "Lista de zboruri nu poate fi null.");
        Objects.requireNonNull(csvPath, "Calea fișierului CSV nu poate fi null.");

        if (csvPath.getParent() != null) {
            Files.createDirectories(csvPath.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8)) {
            writer.write("CodZbor,Tip,Destinatie,OraProgramata,Poarta,Stare,IntarziereMin,Detalii");
            writer.newLine();

            List<String> lines = flights.stream()
                    .map(this::toCsvLine)
                    .toList();

            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private String toCsvLine(Flight flight) {
        String type = switch (flight) {
            case CommercialFlight _ -> "COMERCIAL";
            case CargoFlight _ -> "CARGO";
            case EmergencyFlight _ -> "URGENTA";
        };
        String details = switch (flight) {
            case CommercialFlight cf -> cf.getBoardedCount() + "/" + cf.getMaxCapacity() + " pasageri";
            case CargoFlight cg -> cg.getCurrentCargoWeightTons() + "/" + cg.getMaxCargoWeightTons() + " tone";
            case EmergencyFlight ef -> ef.getPriority() + " - " + ef.getEmergencyReason();
        };
        return String.join(",",
                escapeCsv(flight.getFlightCode()),
                type,
                escapeCsv(flight.getDestination()),
                flight.getScheduledTime().toString(),
                escapeCsv(flight.getGate()),
                flight.getStatus().name(),
                String.valueOf(flight.getDelayMinutes()),
                escapeCsv(details)
        );
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}