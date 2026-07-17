package vn.edu.gdu.ch4_lab_spring_jpa.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.edu.gdu.ch4_lab_spring_jpa.entity.Student;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    // Spring Data JPA tự động cung cấp các phương thức CRUD:
    // - save(entity)       : Thêm mới hoặc cập nhật
    // - findById(id)       : Tìm theo khóa chính
    // - findAll()          : Lấy tất cả bản ghi
    // - deleteById(id)     : Xóa theo khóa chính
    // - count()            : Đếm tổng số bản ghi
    // - existsById(id)     : Kiểm tra tồn tại theo ID

    // 1. Tìm sinh viên theo mã sinh viên
    Optional<Student> findByStudentCode(String studentCode);

    // 2. Tìm sinh viên theo email
    Optional<Student> findByEmail(String email);

    // 3. Tìm sinh viên theo họ tên (không phân biệt hoa thường, tìm gần đúng)
    List<Student> findByFullNameContainingIgnoreCase(String keyword);

    // 4. Tìm sinh viên có GPA lớn hơn hoặc bằng giá trị chỉ định
    List<Student> findByGpaGreaterThanEqual(BigDecimal minGpa);
}
