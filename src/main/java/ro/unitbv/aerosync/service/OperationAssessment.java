package ro.unitbv.aerosync.service;

public record OperationAssessment(
        String flightCode,
        double feeRon,
        String priorityLevel,
        String ruleApplied
) {
    @Override
    public String toString() {
        return String.format("[%s] Taxă: %.2f RON | Prioritate: %s | Regulă: %s",
                flightCode, feeRon, priorityLevel, ruleApplied);
    }
}