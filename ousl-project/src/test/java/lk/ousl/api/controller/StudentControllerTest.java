package lk.ousl.api.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import lk.ousl.api.dto.StudentRequest;
import lk.ousl.api.dto.StudentResponse;
import lk.ousl.api.exception.DuplicateResourceException;
import lk.ousl.api.exception.GlobalExceptionHandler;
import lk.ousl.api.exception.ResourceNotFoundException;
import lk.ousl.api.service.StudentService;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private StudentService studentService;

    @InjectMocks
    private StudentController studentController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void createStudent_success() throws Exception {
        StudentResponse response = new StudentResponse(1L, "S001", "Alice Perera", "alice@example.com", "CS");
        when(studentService.createStudent(any(StudentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"S001\",\"fullName\":\"Alice Perera\",\"email\":\"alice@example.com\",\"course\":\"CS\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.studentNumber").value("S001"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    void createStudent_validationError_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"\",\"fullName\":\"\",\"email\":\"bad-email\",\"course\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.studentNumber").exists())
                .andExpect(jsonPath("$.validationErrors.fullName").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.course").exists());
    }

    @Test
    void createStudent_duplicate_returnsConflict() throws Exception {
        when(studentService.createStudent(any(StudentRequest.class)))
                .thenThrow(new DuplicateResourceException("Student number already exists: S001"));

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"S001\",\"fullName\":\"Alice Perera\",\"email\":\"alice@example.com\",\"course\":\"CS\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Student number already exists: S001"));
    }

    @Test
    void getAllStudents_success() throws Exception {
        List<StudentResponse> list = List.of(
                new StudentResponse(1L, "S001", "Alice Perera", "alice@example.com", "CS"));
        when(studentService.getAllStudents()).thenReturn(list);

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].studentNumber").value("S001"));
    }

    @Test
    void getStudentById_found() throws Exception {
        StudentResponse response = new StudentResponse(1L, "S001", "Alice Perera", "alice@example.com", "CS");
        when(studentService.getStudentById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Alice Perera"));
    }

    @Test
    void getStudentById_notFound() throws Exception {
        when(studentService.getStudentById(99L)).thenThrow(new ResourceNotFoundException("Student not found with id: 99"));

        mockMvc.perform(get("/api/v1/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"));
    }

    @Test
    void updateStudent_success() throws Exception {
        StudentResponse response = new StudentResponse(1L, "S001", "Alice Updated", "alice2@example.com", "SE");
        when(studentService.updateStudent(eq(1L), any(StudentRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNumber\":\"S001\",\"fullName\":\"Alice Updated\",\"email\":\"alice2@example.com\",\"course\":\"SE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Alice Updated"))
                .andExpect(jsonPath("$.course").value("SE"));
    }

    @Test
    void deleteStudent_success() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/v1/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteStudent_notFound() throws Exception {
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Student not found with id: 99"))
                .when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/api/v1/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"));
    }
}
