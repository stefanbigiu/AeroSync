package ro.unitbv.aerosync.service.simulation;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import ro.unitbv.aerosync.domain.Flight;
import ro.unitbv.aerosync.domain.FlightStatus;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class FlightSimulationEngine {
    private final List<Flight> flights;
    private final ObjectProperty<LocalDateTime> simulatedClock;
    private final BooleanProperty running = new SimpleBooleanProperty(false);
    private final Consumer<String> eventLogger;
    private ScheduledExecutorService scheduler;

    public FlightSimulationEngine(List<Flight> flights, LocalDateTime initialTime, Consumer<String> eventLogger) {
        this.flights = Objects.requireNonNull(flights, "Lista de zboruri nu poate fi null.");
        this.simulatedClock = new SimpleObjectProperty<>(Objects.requireNonNull(initialTime));
        this.eventLogger = eventLogger != null ? eventLogger : _ -> {};
    }

    public LocalDateTime getSimulatedTime() {
        return simulatedClock.get();
    }

    public ObjectProperty<LocalDateTime> simulatedClockProperty() {
        return simulatedClock;
    }

    public boolean isRunning() {
        return running.get();
    }

    public BooleanProperty runningProperty() {
        return running;
    }

    public synchronized void start(long periodSeconds, int minutesPerTick) {
        if (isRunning()) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "AeroSync-Simulation-Thread");
            t.setDaemon(true);
            return t;
        });
        runOnUiThread(() -> running.set(true));
        scheduler.scheduleAtFixedRate(() -> tick(minutesPerTick), periodSeconds, periodSeconds, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        runOnUiThread(() -> running.set(false));
    }

    private void tick(int minutesStep) {
        // Totul rulează pe firul UI: lista observabilă nu este thread-safe.
        runOnUiThread(() -> {
            LocalDateTime nextTime = simulatedClock.get().plusMinutes(minutesStep);
            simulatedClock.set(nextTime);

            for (Flight flight : flights) {
                FlightStatus status = flight.getStatus();
                if (status == FlightStatus.DEPARTED || status == FlightStatus.CANCELLED) {
                    continue;
                }

                LocalDateTime effectiveDeparture = flight.getScheduledTime().plusMinutes(flight.getDelayMinutes());
                long minutesUntilDeparture = Duration.between(nextTime, effectiveDeparture).toMinutes();

                if (minutesUntilDeparture <= 0) {
                    flight.setStatus(FlightStatus.DEPARTED);
                    eventLogger.accept("[SIM] Zborul " + flight.getFlightCode() + " a decolat (DEPARTED).");
                } else if (minutesUntilDeparture <= 40) {
                    if (status != FlightStatus.BOARDING) {
                        flight.setStatus(FlightStatus.BOARDING);
                        eventLogger.accept("[SIM] Zborul " + flight.getFlightCode() + " a intrat în BOARDING.");
                    }
                } else if (ThreadLocalRandom.current().nextInt(100) < 15) {
                    flight.reportDelay(10);
                    eventLogger.accept("[SIM] Întârziere meteo/tehnică +10 min pe zborul " + flight.getFlightCode());
                }
            }
        });
    }

    private void runOnUiThread(Runnable action) {
        try {
            if (Platform.isFxApplicationThread()) {
                action.run();
            } else {
                Platform.runLater(action);
            }
        } catch (IllegalStateException _) {
            action.run();
        }
    }
}