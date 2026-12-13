package lk.ousl.api.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StudentDtoTest {

    @Test
    void studentRequest_noArgConstructorAndSetters() {
        StudentRequest request = new StudentRequest();
        request.setStudentNumber("S001");
        request.setFullName("Alice Perera");
        request.setEmail("alice@example.com");
        request.setCourse("Computer Science");

        assertEquals("S001", request.getStudentNumber());
        assertEquals("Alice Perera", request.getFullName());
        assertEquals("alice@example.com", request.getEmail());
        assertEquals("Computer Science", request.getCourse());
    }

    @Test
    void studentResponse_noArgConstructorAndSetters() {
        StudentResponse response = new StudentResponse();
        response.setId(1L);
        response.setStudentNumber("S001");
        response.setFullName("Alice Perera");
        response.setEmail("alice@example.com");
        response.setCourse("Computer Science");

        assertEquals(1L, response.getId());
        assertEquals("S001", response.getStudentNumber());
        assertEquals("Alice Perera", response.getFullName());
        assertEquals("alice@example.com", response.getEmail());
        assertEquals("Computer Science", response.getCourse());
    }
}
