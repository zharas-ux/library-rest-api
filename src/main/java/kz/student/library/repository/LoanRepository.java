package kz.student.library.repository;
import kz.student.library.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface LoanRepository extends JpaRepository<Loan, Long> {
    long countByReaderIdAndReturnDateIsNull(Long readerId);
    boolean existsByReaderIdAndReturnDateIsNullAndDueDateBefore(Long readerId, LocalDate date);

    boolean existsByBookIdAndReturnDateIsNull(Long bookId);

    List<Loan> findByReaderId(Long readerId);
    List<Loan> findByReturnDateIsNullAndDueDateBefore(LocalDate date);
}
