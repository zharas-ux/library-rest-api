package kz.student.library.dto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
public record AuthorRequest(
        @NotBlank String fullName,
        @Min(0) Integer birthYear
) {
}
