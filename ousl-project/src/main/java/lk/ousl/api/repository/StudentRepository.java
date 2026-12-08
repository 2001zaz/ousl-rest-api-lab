package lk.ousl.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.ousl.api.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByStudentNumber(String studentNumber);
    Optional<Student> findByEmail(String email);
}
