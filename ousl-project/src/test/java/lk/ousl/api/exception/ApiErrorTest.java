package lk.ousl.api.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ApiErrorTest {

    @Test
    void apiError_noArgConstructorAndSetters() {
        LocalDateTime timestamp = LocalDateTime.now();
        Map<String, String> validationErrors = Map.of("email", "Email must be valid");

        ApiError error = new ApiError();
        error.setTimestamp(timestamp);
        error.setStatus(400);
        error.setError("Bad Request");
        error.setMessage("Validation failed");
        error.setPath("/api/v1/students");
        error.setValidationErrors(validationErrors);

        assertEquals(timestamp, error.getTimestamp());
        assertEquals(400, error.getStatus());
        assertEquals("Bad Request", error.getError());
        assertEquals("Validation failed", error.getMessage());
        assertEquals("/api/v1/students", error.getPath());
        assertEquals(validationErrors, error.getValidationErrors());
    }
}
