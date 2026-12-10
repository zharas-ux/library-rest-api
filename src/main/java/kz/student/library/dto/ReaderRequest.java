package kz.student.library.dto;
import jakarta.validation.constraints.*;
public record ReaderRequest(
        @NotBlank String fullName,
        @NotBlank @Email String email,
        String phone
) {
}
