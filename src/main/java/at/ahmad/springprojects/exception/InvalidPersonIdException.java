package at.ahmad.springprojects.exception;

public class InvalidPersonIdException extends RuntimeException {
    public InvalidPersonIdException(String message) {
        super(message);
    }
}
