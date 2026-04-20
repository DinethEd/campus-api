package uk.ac.westminster.smartcampus.api.exception;

/** Thrown when a resource references another id that is missing from the store. */
public class LinkedResourceNotFoundException extends RuntimeException {
    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
