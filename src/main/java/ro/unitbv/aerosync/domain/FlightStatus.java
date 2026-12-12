package ro.unitbv.aerosync.domain;

public enum FlightStatus {
    SCHEDULED(true, true),
    BOARDING(true, true),
    DELAYED(true, true),
    DEPARTED(false, false),
    CANCELLED(false, false);

    private final boolean allowsBoarding;
    private final boolean allowsGateChange;

    FlightStatus(boolean allowsBoarding, boolean allowsGateChange) {
        this.allowsBoarding = allowsBoarding;
        this.allowsGateChange = allowsGateChange;
    }

    public boolean allowsBoarding() {
        return allowsBoarding;
    }

    public boolean allowsGateChange() {
        return allowsGateChange;
    }
}