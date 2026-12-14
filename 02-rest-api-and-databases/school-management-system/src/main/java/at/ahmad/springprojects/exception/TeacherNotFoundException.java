package at.ahmad.springprojects.exception;

public class TeacherNotFoundException extends RuntimeException {
    public TeacherNotFoundException(Long id) {
        super("Teacher with id " + id + " was not found");
    }
}
