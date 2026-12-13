package lk.ousl.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentRequest {

    @NotBlank(message = "Student number is required")
    private String studentNumber;

    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Course is required")
    private String course;

    public StudentRequest() {
    }

    public StudentRequest(String studentNumber, String fullName, String email, String course) {
        this.studentNumber = studentNumber;
        this.fullName = fullName;
        this.email = email;
        this.course = course;
    }
}
