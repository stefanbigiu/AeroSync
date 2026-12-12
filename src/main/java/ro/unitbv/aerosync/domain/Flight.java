package ro.unitbv.aerosync.domain;

import javafx.beans.property.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public sealed abstract class Flight implements Serializable permits CommercialFlight, CargoFlight, EmergencyFlight {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String flightCode;
    private final String destination;
    private LocalDateTime scheduledTime;

    private transient ReadOnlyStringWrapper gate = new ReadOnlyStringWrapper();
    private transient ReadOnlyObjectWrapper<FlightStatus> status = new ReadOnlyObjectWrapper<>(FlightStatus.SCHEDULED);
    private transient ReadOnlyIntegerWrapper delayMinutes = new ReadOnlyIntegerWrapper(0);

    protected Flight(String flightCode, String destination, String gate, LocalDateTime scheduledTime) {
        if (flightCode == null || flightCode.isBlank()) {
            throw new IllegalArgumentException("Codul zborului este obligatoriu.");
        }
        if (destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Destinația este obligatorie.");
        }
        this.flightCode = flightCode;
        this.destination = destination;
        this.gate.set(Objects.requireNonNull(gate, "Poarta nu poate fi null."));
        this.scheduledTime = Objects.requireNonNull(scheduledTime, "Ora programată nu poate fi null.");
    }

    public String getFlightCode() {
        return flightCode;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = Objects.requireNonNull(scheduledTime);
    }

    public String getGate() {
        return gate.get();
    }

    public ReadOnlyStringProperty gateProperty() {
        return gate.getReadOnlyProperty();
    }

    public void changeGate(String newGate) {
        if (!getStatus().allowsGateChange()) {
            throw new IllegalStateException(
                    "Nu se poate schimba poarta pentru zborul " + flightCode + " aflat în starea " + getStatus()
            );
        }
        if (newGate == null || newGate.isBlank()) {
            throw new IllegalArgumentException("Noua poartă nu poate fi goală.");
        }
        this.gate.set(newGate.trim());
    }

    public FlightStatus getStatus() {
        return status.get();
    }

    public ReadOnlyObjectProperty<FlightStatus> statusProperty() {
        return status.getReadOnlyProperty();
    }

    public void setStatus(FlightStatus newStatus) {
        Objects.requireNonNull(newStatus, "Starea nu poate fi null.");
        FlightStatus current = getStatus();
        if (current == FlightStatus.DEPARTED || current == FlightStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Zborul " + flightCode + " are o stare finală: " + current
            );
        }
        this.status.set(newStatus);
    }

    public int getDelayMinutes() {
        return delayMinutes.get();
    }

    public ReadOnlyIntegerProperty delayMinutesProperty() {
        return delayMinutes.getReadOnlyProperty();
    }

    public void reportDelay(int minutes) {
        if (minutes <= 0) {
            throw new IllegalArgumentException("Minutele de întârziere trebuie să fie pozitive.");
        }
        setStatus(FlightStatus.DELAYED);
        this.delayMinutes.set(getDelayMinutes() + minutes);
    }

    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeUTF(getGate());
        out.writeObject(getStatus());
        out.writeInt(getDelayMinutes());
    }

    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.gate = new ReadOnlyStringWrapper(in.readUTF());
        this.status = new ReadOnlyObjectWrapper<>((FlightStatus) in.readObject());
        this.delayMinutes = new ReadOnlyIntegerWrapper(in.readInt());
    }

    @Override
    public String toString() {
        return String.format("[%s] -> %s | Poarta: %s | Ora: %s | Stare: %s",
                flightCode, destination, getGate(), scheduledTime, getStatus());
    }
}