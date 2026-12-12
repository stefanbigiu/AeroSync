package ro.unitbv.aerosync.domain;

import java.io.Serial;
import java.time.LocalDateTime;

public final class CargoFlight extends Flight {
    @Serial
    private static final long serialVersionUID = 1L;

    private final double maxCargoWeightTons;
    private final double cargoVolumeCubicMeters;
    private double currentCargoWeightTons;

    public CargoFlight(String flightCode, String destination, String gate,
                       LocalDateTime scheduledTime, double maxCargoWeightTons, double cargoVolumeCubicMeters) {
        this(flightCode, destination, gate, scheduledTime, maxCargoWeightTons, cargoVolumeCubicMeters, 0.0);
    }

    public CargoFlight(String flightCode, String destination, String gate,
                       LocalDateTime scheduledTime, double maxCargoWeightTons,
                       double cargoVolumeCubicMeters, double currentCargoWeightTons) {
        super(flightCode, destination, gate, scheduledTime);
        if (maxCargoWeightTons <= 0 || cargoVolumeCubicMeters <= 0) {
            throw new IllegalArgumentException("Tonajul și volumul cargo trebuie să fie pozitive.");
        }
        if (currentCargoWeightTons < 0 || currentCargoWeightTons > maxCargoWeightTons) {
            throw new IllegalArgumentException("Încărcătura curentă este invalidă față de capacitatea maximă.");
        }
        this.maxCargoWeightTons = maxCargoWeightTons;
        this.cargoVolumeCubicMeters = cargoVolumeCubicMeters;
        this.currentCargoWeightTons = currentCargoWeightTons;
    }

    public double getMaxCargoWeightTons() {
        return maxCargoWeightTons;
    }

    public double getCargoVolumeCubicMeters() {
        return cargoVolumeCubicMeters;
    }

    public double getCurrentCargoWeightTons() {
        return currentCargoWeightTons;
    }

    public void loadCargo(double tons) {
        if (getStatus() == FlightStatus.DEPARTED || getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Nu se poate încărca marfă: zborul " + getFlightCode() + " are starea " + getStatus());
        }
        if (tons <= 0 || currentCargoWeightTons + tons > maxCargoWeightTons) {
            throw new IllegalArgumentException("Tonaj invalid sau depășește capacitatea maximă cargo.");
        }
        this.currentCargoWeightTons += tons;
    }
}