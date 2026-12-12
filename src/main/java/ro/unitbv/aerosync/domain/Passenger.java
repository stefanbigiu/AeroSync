package ro.unitbv.aerosync.domain;

import java.io.Serializable;
import java.util.Objects;

public record Passenger(
        String id,
        String firstName,
        String lastName,
        String nationality
) implements Serializable {
    public Passenger {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identificatorul pasagerului este obligatoriu.");
        }
        Objects.requireNonNull(firstName, "Prenumele nu poate fi null.");
        Objects.requireNonNull(lastName, "Numele nu poate fi null.");
        Objects.requireNonNull(nationality, "Cetățenia nu poate fi null.");
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}