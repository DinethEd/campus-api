package uk.ac.westminster.smartcampus.api.exception;

/** Thrown when delete room is requested but the room still has sensors. */
public class RoomNotEmptyException extends RuntimeException {
    public RoomNotEmptyException(String message) {
        super(message);
    }
}
