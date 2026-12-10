package kz.student.library.dto;
import kz.student.library.entity.Reader;
public record ReaderResponse(
        Long id,
        String fullName,
        String email,
        String phone
) {
    public static ReaderResponse from(Reader r){
        return new ReaderResponse(r.getId(), r.getFullName(), r.getEmail(), r.getPhone());
    }
}
