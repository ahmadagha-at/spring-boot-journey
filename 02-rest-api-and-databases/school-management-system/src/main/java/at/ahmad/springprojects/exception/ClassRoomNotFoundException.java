package at.ahmad.springprojects.exception;

public class ClassRoomNotFoundException extends RuntimeException {
    public ClassRoomNotFoundException(Long id) {
        super("ClassRoom with id " + id + " was not found");
    }
}
