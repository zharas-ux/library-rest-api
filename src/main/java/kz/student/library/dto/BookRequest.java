package kz.student.library.dto;
import jakarta.validation.constraints.*;
public record BookRequest(
        @NotBlank String title,
        @NotBlank String isbn,
        @Min(0) Integer publishYear,
        @NotNull @Positive Integer totalCopies,
        @NotNull @Positive Long authorId
) {
}
