package vn.edu.gdu.ch4_lab_spring_jpa.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.gdu.ch4_lab_spring_jpa.entity.Student;
import vn.edu.gdu.ch4_lab_spring_jpa.repository.StudentRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController                         // Đây là REST Controller, trả về JSON
@RequestMapping("/api/students")        // Tất cả API bắt đầu bằng /api/students
public class StudentController {

    private final StudentRepository studentRepository;

    // Constructor Injection (tiêm phụ thuộc qua Constructor)
    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // ── 1. API lấy danh sách tất cả sinh viên ──
    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // ── 2. API lấy sinh viên theo ID ──
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> student = studentRepository.findById(id);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ── 3. API thêm mới sinh viên ──
    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student savedStudent = studentRepository.save(student);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
    }

    // ── 4. API cập nhật sinh viên ──
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable Long id,
            @RequestBody Student studentDetails) {
        Optional<Student> existingStudent = studentRepository.findById(id);
        if (existingStudent.isPresent()) {
            Student student = existingStudent.get();
            student.setStudentCode(studentDetails.getStudentCode());
            student.setFullName(studentDetails.getFullName());
            student.setEmail(studentDetails.getEmail());
            student.setGpa(studentDetails.getGpa());
            student.setEnrollmentDate(studentDetails.getEnrollmentDate());
            Student updatedStudent = studentRepository.save(student);
            return ResponseEntity.ok(updatedStudent);
        }
        return ResponseEntity.notFound().build();
    }

    // ── 5. API xóa sinh viên ──
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // ── 6. API đếm tổng số sinh viên ──
    @GetMapping("/count")
    public long countStudents() {
        return studentRepository.count();
    }

    // ── 7. API tìm sinh viên theo mã sinh viên ──
    @GetMapping("/code/{studentCode}")
    public ResponseEntity<Student> getStudentByCode(@PathVariable String studentCode) {
        Optional<Student> student = studentRepository.findByStudentCode(studentCode);
        return student.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ── 8. API tìm kiếm sinh viên theo họ tên ──
    @GetMapping("/search")
    public List<Student> searchStudents(@RequestParam String keyword) {
        return studentRepository.findByFullNameContainingIgnoreCase(keyword);
    }

    // ── 9. API lọc sinh viên theo GPA tối thiểu ──
    @GetMapping("/gpa")
    public List<Student> getStudentsByMinGpa(@RequestParam BigDecimal minGpa) {
        return studentRepository.findByGpaGreaterThanEqual(minGpa);
    }
}
