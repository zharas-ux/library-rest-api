package kz.student.library;
import kz.student.library.entity.*;
import kz.student.library.repository.*;
import kz.student.library.service.LibraryService;
import kz.student.library.dto.LoanRequest;
import kz.student.library.exception.ApiException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.LocalDate;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {
    @Mock
    AuthorRepository authors;
    @Mock
    BookRepository books;
    @Mock
    LoanRepository loans;
    @Mock
    ReaderRepository readers;
    @InjectMocks
    LibraryService service;
    @Test
    void issueBookDecreasesAvailableCopies(){
        Reader r = new Reader();
        r.setId(1L);
        Book b = new Book();
        b.setTotalCopies(4);
        b.setAvailableCopies(4);

        when(readers.findById(1L)).thenReturn(Optional.of(r));
        when(books.findById(2L)).thenReturn(Optional.of(b));

        when(loans.countByReaderIdAndReturnDateIsNull(1L)).thenReturn(0L);

        when(loans.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));
        service.issueBook(new LoanRequest(1L , 2L));
        assertEquals(3, b.getAvailableCopies());
    }
    @Test
    void issueBookFailsWhenNoCopiesAvailable(){
        Reader r = new Reader();
        r.setId(1L);
        Book b = new Book();
        b.setAvailableCopies(0);

        when (readers.findById(1L)).thenReturn(Optional.of(r));
        when(books.findById(2L)).thenReturn(Optional.of(b));

        assertThrows(
                ApiException.class,
                () -> service.issueBook(new LoanRequest(1L , 2L))
        );

    }
    @Test
    void issueBookFailsWhenReaderAlreadyThreeLoanss(){
        Reader r = new Reader();
        r.setId(1L);
        Book b = new Book();
        b.setAvailableCopies(2);

        when(readers.findById(1L)).thenReturn(Optional.of(r));
        when(books.findById(2L)).thenReturn(Optional.of(b));

        when(loans.countByReaderIdAndReturnDateIsNull(1L)).thenReturn(3L);

        assertThrows(
                ApiException.class,
                () -> service.issueBook(new LoanRequest(1L , 2L))
        );
    }
@Test
void returnBookIncreasesAvailableCopies() {
    Book book = new Book();
    book.setAvailableCopies(1);

    Loan loan = new Loan();
    loan.setBook(book);

    when(loans.findById(10L)).thenReturn(Optional.of(loan));

    service.returnBook(10L);

    assertEquals(2, book.getAvailableCopies());
    assertNotNull(loan.getReturnDate());
}

@Test
void returnBookFailsWhenAlreadyReturned() {
    Book book = new Book();
    book.setAvailableCopies(2);

    Loan loan = new Loan();
    loan.setBook(book);
    loan.setReturnDate(LocalDate.now());

    when(loans.findById(10L)).thenReturn(Optional.of(loan));

    assertThrows(
            ApiException.class,
            () -> service.returnBook(10L)
    );
}


@Test
void issueBookFailsWhenReaderHasOverdueLoan() {
    Reader reader = new Reader();
    reader.setId(1L);

    Book book = new Book();
    book.setAvailableCopies(2);

    when(readers.findById(1L)).thenReturn(Optional.of(reader));
    when(books.findById(2L)).thenReturn(Optional.of(book));
    when(loans.countByReaderIdAndReturnDateIsNull(1L)).thenReturn(1L);
    when(loans.existsByReaderIdAndReturnDateIsNullAndDueDateBefore(
            eq(1L), any(LocalDate.class))).thenReturn(true);

    assertThrows(
            ApiException.class,
            () -> service.issueBook(new LoanRequest(1L, 2L))
    );

    assertEquals(2, book.getAvailableCopies());
    verify(books, never()).save(any(Book.class));
}
}
