package vn.edu.gdu.ch4_lab_spring_jpa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity                             // Đánh dấu đây là Entity JPA
@Table(name = "students")           // Ánh xạ đến bảng "students" trong DB
public class Student {

    @Id                             // Đánh dấu trường này là khóa chính
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Tự động tăng
    private Long id;

    @Column(name = "student_code", unique = true, nullable = false, length = 20)
    private String studentCode;     // Mã sinh viên - duy nhất, không null, tối đa 20 ký tự

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;        // Họ tên - không null, tối đa 100 ký tự

    @Column(name = "email", unique = true, nullable = false, length = 150)
    private String email;           // Email - duy nhất, không null, tối đa 150 ký tự

    @Column(name = "gpa", precision = 3, scale = 2)
    private BigDecimal gpa;         // Điểm trung bình - có thể null, precision 3 scale 2

    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate; // Ngày nhập học - có thể null

    // ── Bổ sung thuộc tính quan hệ (Chương 5) ──
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "student_course",                              // Tên bảng liên kết trung gian tự sinh
            joinColumns = @JoinColumn(name = "student_id"),       // Khóa ngoại trỏ về bảng hiện tại (students)
            inverseJoinColumns = @JoinColumn(name = "course_id")  // Khóa ngoại trỏ về bảng đối diện (courses)
    )
    private Set<Course> courses = new HashSet<>();

    // ── 1. Constructor không tham số (BẮT BUỘC cho JPA) ──
    protected Student() {
    }

    // ── 2. Constructor có tham số ──
    public Student(String studentCode, String fullName, String email, BigDecimal gpa, LocalDate enrollmentDate) {
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.email = email;
        this.gpa = gpa;
        this.enrollmentDate = enrollmentDate;
    }

    // ── Hàm tiện ích hỗ trợ liên kết dữ liệu hai chiều ──
    public void enrollInCourse(Course course) {
        this.courses.add(course);
    }

    // ── 3. Getter và Setter ──
    public Long getId() {
        return id;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getGpa() {
        return gpa;
    }

    public void setGpa(BigDecimal gpa) {
        this.gpa = gpa;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate enrollmentDate) {
        this.enrollmentDate = enrollmentDate;
    }

    public Set<Course> getCourses() {
        return courses;
    }

    public void setCourses(Set<Course> courses) {
        this.courses = courses;
    }

    @Override
    public String toString() {
        return "Student{id=" + id +
                ", studentCode='" + studentCode + "'" +
                ", fullName='" + fullName + "'" +
                ", email='" + email + "'" +
                ", gpa=" + gpa +
                ", enrollmentDate=" + enrollmentDate + "}";
    }
}
