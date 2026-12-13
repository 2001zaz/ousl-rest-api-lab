package lk.ousl.api.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class StudentTest {

    @Test
    void setId_updatesId() {
        Student student = new Student();
        student.setId(5L);

        assertEquals(5L, student.getId());
    }
}
