package ro.unitbv.aerosync.domain;

import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyIntegerWrapper;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CommercialFlight extends Flight {
    @Serial
    private static final long serialVersionUID = 1L;

    private final int maxCapacity;
    private final ArrayList<BoardingPass> boardingPasses;
    private transient ReadOnlyIntegerWrapper boardedCount = new ReadOnlyIntegerWrapper(0);
    private transient ReadOnlyIntegerWrapper availableSeats = new ReadOnlyIntegerWrapper();

    public CommercialFlight(String flightCode, String destination, String gate,
                            LocalDateTime scheduledTime, int maxCapacity) {
        super(flightCode, destination, gate, scheduledTime);
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Capacitatea maximă trebuie să fie pozitivă.");
        }
        this.maxCapacity = maxCapacity;
        this.boardingPasses = new ArrayList<>();
        this.availableSeats.set(maxCapacity);
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getBoardedCount() {
        return boardedCount.get();
    }

    public ReadOnlyIntegerProperty boardedCountProperty() {
        return boardedCount.getReadOnlyProperty();
    }

    public int getAvailableSeats() {
        return availableSeats.get();
    }

    public ReadOnlyIntegerProperty availableSeatsProperty() {
        return availableSeats.getReadOnlyProperty();
    }

    public boolean isFull() {
        return boardingPasses.size() >= maxCapacity;
    }

    public void boardPassenger(BoardingPass pass) {
        Objects.requireNonNull(pass, "Tichetul de îmbarcare nu poate fi null.");

        if (!getStatus().allowsBoarding()) {
            throw new IllegalStateException(
                    "Îmbarcare refuzată! Zborul " + getFlightCode() + " are starea: " + getStatus()
            );
        }
        if (!pass.flightCode().equals(getFlightCode())) {
            throw new IllegalArgumentException(
                    "Tichetul aparține zborului " + pass.flightCode() + ", nu zborului " + getFlightCode()
            );
        }
        if (isFull()) {
            throw new IllegalStateException(
                    "Îmbarcare refuzată! Zborul " + getFlightCode() + " a atins capacitatea maximă (" + maxCapacity + ")."
            );
        }

        boolean alreadyBoarded = boardingPasses.stream()
                .anyMatch(bp -> bp.passenger().id().equals(pass.passenger().id()));
        if (alreadyBoarded) {
            throw new IllegalStateException(
                    "Pasagerul " + pass.passenger().fullName() + " este deja îmbarcat."
            );
        }

        boardingPasses.add(pass);
        boardedCount.set(boardingPasses.size());
        availableSeats.set(maxCapacity - boardingPasses.size());
    }

    public List<BoardingPass> getBoardingPasses() {
        return List.copyOf(boardingPasses);
    }

    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
    }

    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.boardedCount = new ReadOnlyIntegerWrapper(boardingPasses.size());
        this.availableSeats = new ReadOnlyIntegerWrapper(maxCapacity - boardingPasses.size());
    }
}