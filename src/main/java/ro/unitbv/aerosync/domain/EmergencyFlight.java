package ro.unitbv.aerosync.domain;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.Objects;

public final class EmergencyFlight extends Flight {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String emergencyReason;
    private final EmergencyPriority priority;

    public EmergencyFlight(String flightCode, String destination, String gate,
                           LocalDateTime scheduledTime, String emergencyReason, EmergencyPriority priority) {
        super(flightCode, destination, gate, scheduledTime);
        if (emergencyReason == null || emergencyReason.isBlank()) {
            throw new IllegalArgumentException("Motivul urgenței este obligatoriu.");
        }
        this.emergencyReason = emergencyReason;
        this.priority = Objects.requireNonNull(priority, "Prioritatea este obligatorie.");
    }

    public String getEmergencyReason() {
        return emergencyReason;
    }

    public EmergencyPriority getPriority() {
        return priority;
    }
}