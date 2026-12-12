package ro.unitbv.aerosync.domain;

import java.io.Serializable;
import java.util.Objects;

public record BoardingPass(
        String passId,
        Passenger passenger,
        String flightCode,
        String seat,
        TravelClass travelClass,
        int checkedBaggageCount,
        boolean priorityPurchased,
        boolean specialAssistanceOrInfant
) implements Serializable {
    public BoardingPass(String passId, Passenger passenger, String flightCode, String seat, int checkedBaggageCount) {
        this(passId, passenger, flightCode, seat, TravelClass.ECONOMY, checkedBaggageCount, false, false);
    }

    public BoardingPass(String passId, Passenger passenger, String flightCode, String seat,
                        int checkedBaggageCount, boolean priorityPurchased, boolean specialAssistanceOrInfant) {
        this(passId, passenger, flightCode, seat, TravelClass.ECONOMY, checkedBaggageCount, priorityPurchased, specialAssistanceOrInfant);
    }

    public BoardingPass {
        if (passId == null || passId.isBlank()) {
            throw new IllegalArgumentException("Codul tichetului este obligatoriu.");
        }
        Objects.requireNonNull(passenger, "Pasagerul este obligatoriu.");
        if (flightCode == null || flightCode.isBlank()) {
            throw new IllegalArgumentException("Codul zborului este obligatoriu.");
        }
        if (seat == null || seat.isBlank()) {
            throw new IllegalArgumentException("Locul atribuit este obligatoriu.");
        }
        Objects.requireNonNull(travelClass, "Clasa tarifară este obligatorie.");
        if (checkedBaggageCount < 0) {
            throw new IllegalArgumentException("Numărul de bagaje nu poate fi negativ.");
        }
    }

    public boolean isPriorityBaggage() {
        return checkedBaggageCount > 2;
    }
}