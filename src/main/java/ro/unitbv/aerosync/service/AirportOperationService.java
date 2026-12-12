package ro.unitbv.aerosync.service;

import ro.unitbv.aerosync.domain.*;

import java.util.Objects;

public class AirportOperationService {
    private static final int FREE_BAGGAGE_LIMIT = 2;
    private static final double EXTRA_BAGGAGE_FEE_RON = 150.0;
    private static final double CARGO_BASE_RATE_PER_TON_RON = 40.0;
    private static final double CARGO_OVERLOAD_SURCHARGE_RON = 1200.0;

    public OperationAssessment evaluate(Flight flight, BoardingPass pass) {
        Objects.requireNonNull(flight, "Zborul nu poate fi null.");

        if (flight instanceof CommercialFlight && pass != null
                && !pass.flightCode().equals(flight.getFlightCode())) {
            throw new IllegalArgumentException("Tichetul nu aparține acestui zbor.");
        }

        return switch (flight) {
            case CommercialFlight cf when cf.getStatus() == FlightStatus.DELAYED && cf.getDelayMinutes() > 60 -> {
                String priority = determineCommercialPriority(pass);
                yield new OperationAssessment(
                        cf.getFlightCode(),
                        0.0,
                        priority,
                        "Compensație întârziere (" + cf.getDelayMinutes() + " min > 60 min) -> Taxă bagaj 0 RON"
                );
            }

            case CommercialFlight cf when pass != null -> {
                yield evaluateCommercialPass(cf, pass);
            }

            case CommercialFlight cf -> new OperationAssessment(
                    cf.getFlightCode(),
                    0.0,
                    "STANDARD",
                    "Evaluare generală zbor comercial (fără tichet specificat)"
            );

            case CargoFlight cg when cg.getCurrentCargoWeightTons() > 0.80 * cg.getMaxCargoWeightTons() -> {
                double baseFee = cg.getCurrentCargoWeightTons() * CARGO_BASE_RATE_PER_TON_RON;
                double totalFee = baseFee + CARGO_OVERLOAD_SURCHARGE_RON;
                yield new OperationAssessment(
                        cg.getFlightCode(),
                        totalFee,
                        "CARGO_HEAVY",
                        String.format("Încărcătură %.1ft (>80%% din %.1ft) -> Taxă rampă + suprataxă gabarit",
                                cg.getCurrentCargoWeightTons(), cg.getMaxCargoWeightTons())
                );
            }

            case CargoFlight cg -> {
                double totalFee = cg.getCurrentCargoWeightTons() * CARGO_BASE_RATE_PER_TON_RON;
                yield new OperationAssessment(
                        cg.getFlightCode(),
                        totalFee,
                        "CARGO_STANDARD",
                        String.format("Procesare rampă standard pentru %.1ft", cg.getCurrentCargoWeightTons())
                );
            }

            case EmergencyFlight ef -> new OperationAssessment(
                    ef.getFlightCode(),
                    0.0,
                    "ABSOLUT / UMANITAR (" + ef.getPriority() + ")",
                    "Zbor de urgență (" + ef.getEmergencyReason() + ") -> Scutit de taxe"
            );
        };
    }

    private OperationAssessment evaluateCommercialPass(CommercialFlight flight, BoardingPass pass) {
        return switch (pass) {
            case BoardingPass(var passId, Passenger(var pId, var first, var last, var nat),
                              var code, var seat, var travelClass, int bags, boolean prioPurchased, boolean specialNeeds)
                    when bags > FREE_BAGGAGE_LIMIT -> {
                int extraBags = bags - FREE_BAGGAGE_LIMIT;
                double fee = extraBags * EXTRA_BAGGAGE_FEE_RON;
                yield new OperationAssessment(
                        flight.getFlightCode(),
                        fee,
                        determineCommercialPriority(pass),
                        String.format("Pasager %s %s (%s): %d bagaje suplimentare x %.0f RON",
                                first, last, passId, extraBags, EXTRA_BAGGAGE_FEE_RON)
                );
            }
            case BoardingPass(var passId, Passenger(var pId, var first, var last, var nat),
                              var code, var seat, var travelClass, int bags, boolean prioPurchased, boolean specialNeeds)
                    when prioPurchased || specialNeeds -> new OperationAssessment(
                    flight.getFlightCode(),
                    0.0,
                    "MARE (Priority / Asistență Specială)",
                    String.format("Pasager %s %s (%s): îmbarcare prioritară fără taxe suplimentare",
                            first, last, passId)
            );
            case BoardingPass(var passId, Passenger(var pId, var first, var last, var nat),
                              var code, var seat, var travelClass, int bags, boolean prioPurchased, boolean specialNeeds) ->
                    new OperationAssessment(
                            flight.getFlightCode(),
                            0.0,
                            "STANDARD",
                            String.format("Pasager %s %s (%s): în limita a %d bagaje incluse",
                                    first, last, passId, FREE_BAGGAGE_LIMIT)
                    );
        };
    }

    private String determineCommercialPriority(BoardingPass pass) {
        if (pass == null) return "STANDARD";
        return (pass.priorityPurchased() || pass.specialAssistanceOrInfant())
                ? "MARE"
                : "STANDARD";
    }
}