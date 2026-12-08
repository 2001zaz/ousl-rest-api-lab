package lk.ousl.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.ousl.api.dto.StudentRequest;
import lk.ousl.api.dto.StudentResponse;
import lk.ousl.api.exception.DuplicateResourceException;
import lk.ousl.api.exception.ResourceNotFoundException;
import lk.ousl.api.model.Student;
import lk.ousl.api.repository.StudentRepository;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public StudentResponse createStudent(StudentRequest request) {
        validateUniqueFields(request.getStudentNumber(), request.getEmail(), null);
        Student student = new Student();
        applyRequest(student, request);
        Student saved = studentRepository.save(student);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return toResponse(student);
    }

    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        validateUniqueFields(request.getStudentNumber(), request.getEmail(), id);
        applyRequest(student, request);
        Student saved = studentRepository.save(student);
        return toResponse(saved);
    }

    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        studentRepository.delete(student);
    }

    private void validateUniqueFields(String studentNumber, String email, Long currentId) {
        studentRepository.findByStudentNumber(studentNumber).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateResourceException("Student number already exists: " + studentNumber);
            }
        });

        studentRepository.findByEmail(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateResourceException("Email already exists: " + email);
            }
        });
    }

    private void applyRequest(Student student, StudentRequest request) {
        student.setStudentNumber(request.getStudentNumber().trim());
        student.setFullName(request.getFullName().trim());
        student.setEmail(request.getEmail().trim());
        student.setCourse(request.getCourse().trim());
    }

    private StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getStudentNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getCourse());
    }
}
