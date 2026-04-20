package uk.ac.westminster.smartcampus.api.exception;

/** Thrown when a reading cannot be recorded (e.g. sensor in MAINTENANCE). */
public class SensorUnavailableException extends RuntimeException {
    public SensorUnavailableException(String message) {
        super(message);
    }
}
