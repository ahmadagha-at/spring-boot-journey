# School Management System

---

## Configuration

The application uses environment variables for database configuration, which are referenced in `src/main/resources/application.properties`.

Required environment variables:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
```

---

# Database Tables & Relationships

This project is a small school management system built with Spring Boot, JPA, and PostgreSQL.

The system manages:

* Students
* Teachers
* Employees
* Class rooms
* Subjects
* Teaching assignments

Each Java entity is mapped to a database table.

---

## 1. Table: `students`

## Relationship

A student belongs to exactly one class.

```java
@ManyToOne
@JoinColumn(name = "class_room_id")
private ClassRoom classRoom;
```

## Database Concept

A column named `class_room_id` is created in the `students` table.

Example:

| id   | first_name | last_name | email                                 | class_room_id |
| ---- | ---------- | --------- | ------------------------------------- | ------------- |
| 1001 | Ali        | Ahmad     | [ali@test.at](mailto:ali@test.at)     | 1             |
| 1002 | Sarah      | Berger    | [sara@test.at](mailto:sara@test.at)   | 1             |
| 1003 | Felix      | Mayer     | [mayer@test.at](mailto:mayer@test.at) | 2             |

---

## 2. Table: `class_rooms`

## Relationship to Student

A class has many students.

```java
@OneToMany(mappedBy = "classRoom")
private List<Student> students;
```

The relationship is **not stored** in the `class_rooms` table.

Instead, it is already stored in the `students` table through the `class_room_id` column.

Therefore:

```text
students.class_room_id → class_rooms.id
```

The `students` list exists only in Java, allowing code such as:

```text
classRoom.getStudents();
```

No additional column is created in the database.

---

## 3. Table: `teachers`

## Relationship

A teacher can have many teaching assignments.

```java
@OneToMany(mappedBy = "teacher")
private List<TeachingAssignment> teachingAssignments;
```

There is **no** `teachingAssignments` column in the `teachers` table.

The relationship is stored in the `teaching_assignments` table using the column:

```text
teacher_id
```

---

## 4. Table: `subjects`

## Relationship

A subject can appear in many teaching assignments.

```java
@OneToMany(mappedBy = "subject")
private List<TeachingAssignment> teachingAssignments;
```

## Important

There is **no** `teachingAssignments` column in the `subjects` table.

The relationship is stored in the `teaching_assignments` table using the column:

```text
subject_id
```

---

## 5. Table: `teaching_assignments`

This table is its own entity that connects teachers, classes, and subjects.

It links together:

* Teacher
* Class
* Subject

## Important Fields

| Field       | Description                   |
| ----------- | ----------------------------- |
| `id`        | Unique teaching assignment ID |
| `teacher`   | Which teacher teaches         |
| `classRoom` | Which class is taught         |
| `subject`   | Which subject is taught       |

## Relationships

```java
@ManyToOne
@JoinColumn(name = "teacher_id", nullable = false)
private Teacher teacher;
```

A TeachingAssignment belongs to exactly one teacher.

```java
@ManyToOne
@JoinColumn(name = "class_room_id", nullable = false)
private ClassRoom classRoom;
```

A TeachingAssignment belongs to exactly one class.

```java
@ManyToOne
@JoinColumn(name = "subject_id", nullable = false)
private Subject subject;
```

A TeachingAssignment belongs to exactly one subject.

## Database Concept

Example:

| id | teacher_id | class_room_id | subject_id |
| -- | ---------- | ------------- | ---------- |
| 1  | 2001       | 1             | 1          |
| 2  | 2001       | 2             | 1          |
| 3  | 2002       | 1             | 2          |

Meaning:

| teacher_id | class_room_id | subject_id | Description                               |
| ---------- | ------------- | ---------- | ----------------------------------------- |
| 2001       | 1             | 1          | Teacher 2001 teaches Subject 1 in Class 1 |
| 2001       | 2             | 1          | Teacher 2001 teaches Subject 1 in Class 2 |
| 2002       | 1             | 2          | Teacher 2002 teaches Subject 2 in Class 1 |

---

## 6. Table: `employees`

The `employees` table stores school employees.

## Relationship

`Employee` currently has no relationship with other tables.

Each employee is stored independently.

---

# Controllers & Endpoints

The system provides REST endpoints through six main controllers.

### 1. ClassRoomController (`/api/classes`)

* `GET /api/classes` - Retrieves all classes.
* `GET /api/classes/{id}` - Retrieves a single class.
* `POST /api/classes` - Creates a new class.
* `PUT /api/classes/{id}` - Updates the class name.
* `DELETE /api/classes/{id}` - Deletes a class (only if no students or teaching assignments belong to it).
* `GET /api/classes/{id}/students` - Retrieves all students in the class.
* `GET /api/classes/{id}/teachers` or `/assignments` - Retrieves the teaching assignments for the class.

### 2. SubjectController (`/api/subjects`)

* `GET /api/subjects` - Retrieves all subjects.
* `GET /api/subjects/{id}` - Retrieves a single subject.
* `POST /api/subjects` - Creates a new subject (name must be unique).
* `PUT /api/subjects/{id}` - Updates the subject name.
* `DELETE /api/subjects/{id}` - Deletes a subject (only if no active teaching assignments exist).

### 3. TeacherController (`/api/teachers`)

* `GET /api/teachers` - Retrieves all teachers.
* `GET /api/teachers/{id}` - Retrieves a single teacher.
* `POST /api/teachers` - Creates a new teacher (IDs start at `2001`).
* `PUT /api/teachers/{id}` - Updates teacher information (e.g., name, email).
* `DELETE /api/teachers/{id}` - Deletes a teacher (prevented by the database constraint if teaching assignments exist).
* `GET /api/teachers/{id}/assignments` - Retrieves all teaching assignments of the teacher.

### 4. StudentController (`/api/students`)

* `GET /api/students` - Retrieves all students.
* `GET /api/students/{id}` - Retrieves a single student.
* `POST /api/students` - Creates a new student (IDs start at `1001` within a class).
* `PUT /api/students/{id}` - Updates student information.
* `DELETE /api/students/{id}` - Deletes a student.

### 5. EmployeeController (`/api/employees`)

* `GET /api/employees` - Retrieves all employees.
* `GET /api/employees/{id}` - Retrieves a single employee.
* `POST /api/employees` - Creates a new employee (IDs start at `3001`).
* `PUT /api/employees/{id}` - Updates employee information.
* `DELETE /api/employees/{id}` - Deletes an employee.

### 6. TeachingAssignmentController (`/api/teaching-assignments`)

* `GET /api/teaching-assignments` - Retrieves all teaching assignments.
* `POST /api/teaching-assignments` - Creates a new relationship between a teacher, class, and subject.

---

# Services

The service classes (`StudentService`, `TeacherService`, etc.) coordinate the data flow between repositories and controllers.

* They enforce business rules (e.g., unique email addresses).
* They verify generated IDs after saving (e.g., student IDs must start with `1`, teacher IDs with `2`, employee IDs with `3`).
* **Security:** Using `@Transactional`, the entire operation is automatically rolled back if an ID verification or any subsequent validation fails, preventing inconsistent data from remaining in the database.

---

# DTOs & Exception Handling

* **DTOs (Data Transfer Objects):** Act as a protective layer for API requests. They filter unwanted input, prevent exposing internal fields in API responses, and validate required fields (e.g., email format, `@NotBlank`) before the controller processes the request.
* **Global Exception Handling:** Catches application exceptions (such as `EntityNotFoundException` and validation errors) centrally and converts them into clean JSON responses.
* **Database Security:** Database exceptions (`DataIntegrityViolationException`, e.g., foreign key or unique constraint violations) are caught and returned as `409 Conflict`. This prevents internal PostgreSQL details (such as schema and table names) from being exposed and avoids application crashes.

---

# API Testing & Verification

All endpoints have been thoroughly tested for correctness, validation, and security.

The test cases and endpoint definitions are documented in the `requests.http` file and can be executed directly from there.
