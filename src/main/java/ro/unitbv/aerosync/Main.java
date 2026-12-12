package ro.unitbv.aerosync;

import ro.unitbv.aerosync.domain.*;
import ro.unitbv.aerosync.io.StorageService;
import ro.unitbv.aerosync.service.analytics.AirportAnalyticsService;
import ro.unitbv.aerosync.service.simulation.FlightSimulationEngine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("=== AEROSYNC - DEMONSTRAȚIE ITERAȚIA 5 ===\n");

        LocalDateTime now = LocalDateTime.of(2026, 12, 12, 13, 0);

        CommercialFlight f1 = new CommercialFlight("RO301", "Viena", "A12", now.plusMinutes(45), 180);
        CommercialFlight f2 = new CommercialFlight("RO305", "Viena", "A14", now.plusHours(2), 150);
        CommercialFlight f3 = new CommercialFlight("LH1655", "Munchen", "B04", now.plusHours(3), 150);
        CargoFlight f4 = new CargoFlight("CG804", "Leipzig", "C03", now.plusHours(4), 45.0, 300.0);
        EmergencyFlight f5 = new EmergencyFlight("MED01", "Paris", "H01", now.plusMinutes(25),
                "Transport organe", EmergencyPriority.ABSOLUTE);

        f1.setStatus(FlightStatus.BOARDING);
        Passenger p1 = new Passenger("1990101123456", "Andrei", "Ionescu", "RO");
        Passenger p2 = new Passenger("2980505654321", "Elena", "Vasilescu", "RO");
        f1.boardPassenger(new BoardingPass("BP-01", p1, "RO301", "10A", 1));
        f1.boardPassenger(new BoardingPass("BP-02", p2, "RO301", "10B", 2));
        f2.reportDelay(40);
        f3.reportDelay(20);

        List<Flight> flights = new ArrayList<>(List.of(f1, f2, f3, f4, f5));

        System.out.println("--- 1. Raport Analitic (Stream API) ---");
        AirportAnalyticsService analytics = new AirportAnalyticsService();
        System.out.println(analytics.generateExecutiveReport(flights));

        System.out.println("--- 2. Persistență Binară (Snapshot) și Export CSV ---");
        StorageService storage = new StorageService();
        Path snapshotPath = Path.of("data", "aerosync_snapshot.dat");
        Path csvPath = Path.of("data", "aerosync_report.csv");

        storage.saveSnapshot(flights, snapshotPath);
        System.out.println("Snapshot salvat pe disc: " + snapshotPath.toAbsolutePath());

        flights.clear();
        System.out.println("Lista din memorie după golire: " + flights.size() + " zboruri.");

        flights.addAll(storage.loadSnapshot(snapshotPath));
        System.out.println("Lista după restaurare din snapshot: " + flights.size() + " zboruri.");

        storage.exportFlightsToCsv(flights, csvPath);
        System.out.println("\nConținut fișier CSV generat:");
        System.out.println(Files.readString(csvPath));

        System.out.println("--- 3. Simulare Concurentă în Fundal (4 secunde) ---");
        FlightSimulationEngine sim = new FlightSimulationEngine(flights, now, System.out::println);
        sim.start(1, 15);
        Thread.sleep(4200);
        sim.stop();
        System.out.println("Ceas final simulat: " + sim.getSimulatedTime());
    }
}