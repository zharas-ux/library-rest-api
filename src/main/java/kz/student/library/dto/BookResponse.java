package kz.student.library.dto;
import kz.student.library.entity.Book;
public record BookResponse(
        Long id,String title,String isbn,Integer publishYear, Integer totalCopies, Integer availableCopies, Long authorId , String aurhorName
) {
    public static BookResponse from(Book b){
        return new BookResponse(
                b.getId(),
                b.getTitle(),
                b.getIsbn(),
                b.getPublishYear(),
                b.getTotalCopies(),
                b.getAvailableCopies(),
                b.getAuthor().getId(),
                b.getAuthor().getFullName()
        );
    }
}
