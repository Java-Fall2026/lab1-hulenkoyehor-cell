package ua.fitness.model;

/**
 * Immutable record representing a gym locker assigned to visitors.
 */
public record LockerRecord(String lockerNumber, String zone) {
}