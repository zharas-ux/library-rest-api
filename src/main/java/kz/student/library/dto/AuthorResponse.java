package kz.student.library.dto;
import kz.student.library.entity.Author;
public record AuthorResponse(Long id, String fullName , Integer birthYear) {
    public static AuthorResponse from(Author a){
        return new AuthorResponse(
                a.getId(),
                a.getFullName(),
                a.getBirthYear());
    }
}
