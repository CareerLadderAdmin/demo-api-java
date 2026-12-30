package com.example.studentapi;

import java.util.List;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(
        origins = "${FRONTEND_URL:http://localhost:5173}",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
public class StudentController {

    public record Student(String name, String email, Integer courseId) {
        boolean isInvalid() {
            return name == null || name.isBlank() || email == null || email.isBlank() || courseId == null;
        }
    }

    private final JdbcTemplate db;

    public StudentController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "backend", "Java");
    }

    @GetMapping("/courses")
    public List<Map<String, Object>> courses() {
        return db.queryForList("SELECT id, name FROM courses ORDER BY id");
    }

    // READ
    @GetMapping("/students")
    public List<Map<String, Object>> list() {
        return db.queryForList("""
                SELECT s.id, s.name, s.email, s.course_id AS courseId, c.name AS course
                FROM students s JOIN courses c ON s.course_id = c.id ORDER BY s.id""");
    }

    // CREATE
    @PostMapping("/students")
    public ResponseEntity<Map<String, String>> add(@RequestBody Student s) {
        if (s.isInvalid()) return badRequest();
        db.update("INSERT INTO students (name, email, course_id) VALUES (?, ?, ?)",
                s.name().strip(), s.email().strip(), s.courseId());
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Student added"));
    }

    // UPDATE
    @PutMapping("/students/{id}")
    public ResponseEntity<Map<String, String>> update(@PathVariable int id, @RequestBody Student s) {
        if (s.isInvalid()) return badRequest();
        if (db.queryForList("SELECT id FROM students WHERE id = ?", id).isEmpty()) return notFound();
        db.update("UPDATE students SET name = ?, email = ?, course_id = ? WHERE id = ?",
                s.name().strip(), s.email().strip(), s.courseId(), id);
        return ResponseEntity.ok(Map.of("message", "Student updated"));
    }

    // DELETE
    @DeleteMapping("/students/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable int id) {
        if (db.update("DELETE FROM students WHERE id = ?", id) == 0) return notFound();
        return ResponseEntity.ok(Map.of("message", "Student deleted"));
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<Map<String, String>> duplicate() {
        return error(HttpStatus.CONFLICT, "Email already exists");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> badRequest() {
        return error(HttpStatus.BAD_REQUEST, "Name, email and course are required");
    }

    private ResponseEntity<Map<String, String>> notFound() {
        return error(HttpStatus.NOT_FOUND, "Student not found");
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
