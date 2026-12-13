package lk.ousl.api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentResponse {

    private Long id;
    private String studentNumber;
    private String fullName;
    private String email;
    private String course;

    public StudentResponse() {
    }

    public StudentResponse(Long id, String studentNumber, String fullName, String email, String course) {
        this.id = id;
        this.studentNumber = studentNumber;
        this.fullName = fullName;
        this.email = email;
        this.course = course;
    }
}
