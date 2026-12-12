package ro.unitbv.aerosync.service;

import ro.unitbv.aerosync.domain.BoardingPass;
import ro.unitbv.aerosync.domain.TravelClass;

import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

public class BoardingGateService {
    private final String gateName;
    private final PriorityQueue<BoardingPass> boardingQueue;

    public BoardingGateService(String gateName) {
        if (gateName == null || gateName.isBlank()) {
            throw new IllegalArgumentException("Numele porții este obligatoriu.");
        }
        this.gateName = gateName;
        this.boardingQueue = new PriorityQueue<>(
                Comparator.comparingInt(BoardingGateService::calculatePriorityRank)
                        .thenComparing(BoardingPass::passId)
        );
    }

    public static int calculatePriorityRank(BoardingPass pass) {
        if (pass.travelClass() == TravelClass.FIRST_CLASS
                || pass.travelClass() == TravelClass.BUSINESS
                || pass.specialAssistanceOrInfant()) {
            return 1;
        }
        if (pass.priorityPurchased() || pass.isPriorityBaggage()) {
            return 2;
        }
        return 3;
    }

    public static String describePriorityGroup(BoardingPass pass) {
        return switch (calculatePriorityRank(pass)) {
            case 1 -> "PRIORITATE MAXIMĂ (First/Business/Asistență)";
            case 2 -> "PRIORITATE MEDIE (Priority)";
            default -> "PRIORITATE STANDARD (Economy)";
        };
    }

    public void enqueue(BoardingPass pass) {
        Objects.requireNonNull(pass, "Tichetul nu poate fi null.");
        boolean alreadyQueued = boardingQueue.stream()
                .anyMatch(p -> p.passId().equals(pass.passId())
                        || (p.flightCode().equals(pass.flightCode())
                        && p.passenger().id().equals(pass.passenger().id())));
        if (alreadyQueued) {
            throw new IllegalStateException(
                    "Pasagerul " + pass.passenger().fullName() + " este deja în coada de îmbarcare.");
        }
        boardingQueue.offer(pass);
    }

    public Optional<BoardingPass> pollNext() {
        return Optional.ofNullable(boardingQueue.poll());
    }

    public Optional<BoardingPass> peekNext() {
        return Optional.ofNullable(boardingQueue.peek());
    }

    public boolean hasWaitingPassengers() {
        return !boardingQueue.isEmpty();
    }

    public int getQueueSize() {
        return boardingQueue.size();
    }

    public String getGateName() {
        return gateName;
    }
}