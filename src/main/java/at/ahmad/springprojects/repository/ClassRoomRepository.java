package at.ahmad.springprojects.repository;

import at.ahmad.springprojects.model.ClassRoom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClassRoomRepository extends JpaRepository<ClassRoom, Long> {
    boolean existsByName(String name);
}
