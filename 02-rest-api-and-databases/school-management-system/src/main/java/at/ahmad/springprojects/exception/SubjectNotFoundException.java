package at.ahmad.springprojects.exception;

public class SubjectNotFoundException extends RuntimeException {
    public SubjectNotFoundException(Long id) {
        super("Subject with id " + id + " was not found");
    }
}
