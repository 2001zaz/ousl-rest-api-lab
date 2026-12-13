package lk.ousl.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lk.ousl.api.dto.StudentRequest;
import lk.ousl.api.dto.StudentResponse;
import lk.ousl.api.exception.DuplicateResourceException;
import lk.ousl.api.exception.ResourceNotFoundException;
import lk.ousl.api.model.Student;
import lk.ousl.api.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student student;
    private StudentRequest request;

    @BeforeEach
    void setUp() {
        student = new Student(1L, "S001", "Alice Perera", "alice@example.com", "Computer Science");
        request = new StudentRequest("S001", "Alice Perera", "alice@example.com", "Computer Science");
    }

    @Test
    void createStudent_success() {
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.empty());
        when(studentRepository.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenReturn(student);

        StudentResponse response = studentService.createStudent(request);

        assertEquals(1L, response.getId());
        assertEquals("S001", response.getStudentNumber());
        assertEquals("Alice Perera", response.getFullName());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_duplicateStudentNumber_throws() {
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.of(student));

        assertThrows(DuplicateResourceException.class, () -> studentService.createStudent(request));
    }

    @Test
    void createStudent_duplicateEmail_throws() {
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.empty());
        when(studentRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(student));

        assertThrows(DuplicateResourceException.class, () -> studentService.createStudent(request));
    }

    @Test
    void getAllStudents_returnsList() {
        when(studentRepository.findAll()).thenReturn(List.of(student));

        List<StudentResponse> result = studentService.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("S001", result.get(0).getStudentNumber());
    }

    @Test
    void getStudentById_found() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        StudentResponse response = studentService.getStudentById(1L);

        assertEquals("Alice Perera", response.getFullName());
    }

    @Test
    void getStudentById_notFound_throws() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.getStudentById(99L));
    }

    @Test
    void updateStudent_success() {
        StudentRequest update = new StudentRequest("S001", "Alice Updated", "alice2@example.com", "Software Engineering");
        Student updated = new Student(1L, "S001", "Alice Updated", "alice2@example.com", "Software Engineering");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.of(student));
        when(studentRepository.findByEmail("alice2@example.com")).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenReturn(updated);

        StudentResponse response = studentService.updateStudent(1L, update);

        assertEquals("Alice Updated", response.getFullName());
        assertEquals("Software Engineering", response.getCourse());
    }

    @Test
    void updateStudent_notFound_throws() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.updateStudent(99L, request));
    }

    @Test
    void deleteStudent_success() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(1L);

        verify(studentRepository).delete(student);
    }

    @Test
    void deleteStudent_notFound_throws() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> studentService.deleteStudent(99L));
    }

    @Test
    void updateStudent_duplicateStudentNumberDifferentOwner_throws() {
        Student other = new Student(2L, "S001", "Bob Perera", "bob@example.com", "Mathematics");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.of(other));

        assertThrows(DuplicateResourceException.class, () -> studentService.updateStudent(1L, request));
    }

    @Test
    void updateStudent_duplicateEmailDifferentOwner_throws() {
        Student other = new Student(2L, "S999", "Bob Perera", "alice@example.com", "Mathematics");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.of(student));
        when(studentRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(other));

        assertThrows(DuplicateResourceException.class, () -> studentService.updateStudent(1L, request));
    }

    @Test
    void updateStudent_existingEmailOwnedBySameStudent_succeeds() {
        StudentRequest update = new StudentRequest("S001", "Alice Updated", "alice@example.com", "Software Engineering");
        Student updated = new Student(1L, "S001", "Alice Updated", "alice@example.com", "Software Engineering");

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(studentRepository.findByStudentNumber("S001")).thenReturn(Optional.of(student));
        when(studentRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(student));
        when(studentRepository.save(any(Student.class))).thenReturn(updated);

        StudentResponse response = studentService.updateStudent(1L, update);

        assertEquals("Alice Updated", response.getFullName());
        assertEquals("Software Engineering", response.getCourse());
    }
}
