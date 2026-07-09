package at.ahmad.springprojects.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teaching_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeachingAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne
    @JoinColumn(name = "class_room_id", nullable = false)
    private ClassRoom classRoom;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
}
