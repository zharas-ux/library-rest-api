package kz.student.library.dto;
import kz.student.library.entity.Loan;
import java.time.LocalDate;
public record LoanResponse( Long id, Long bookId , String bookTitle , Long readerId , String readerName , LocalDate loanDate , LocalDate dueDate , LocalDate returnDate ) {
    public static LoanResponse from(Loan l){
        return new LoanResponse(
                l.getId(),
                l.getBook().getId(),
                l.getBook().getTitle(),
                l.getReader().getId(),
                l.getReader().getFullName(),
                l.getLoanDate(),
                l.getDueDate(),
                l.getReturnDate()
        );
    }
}
