package kz.student.library.service;
import kz.student.library.entity.*;
import kz.student.library.repository.*;
import kz.student.library.dto.*;
import kz.student.library.exception.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.time.LocalDate;
import java.util.List;
@Service
@Transactional
public class LibraryService {
    private final AuthorRepository authors;
    private final BookRepository books;
    private final ReaderRepository readers;
    private final LoanRepository loans;

    public LibraryService(AuthorRepository authors, BookRepository books, ReaderRepository readers, LoanRepository loans) {
        this.authors = authors;
        this.books = books;
        this.readers = readers;
        this.loans = loans;
    }
    private Author authorOrThrow(Long id){
        return authors.findById(id).orElseThrow(() -> ApiException.notFound("Author not found:" + id));
    }
    private Book bookOrThrow(Long id){
        return books.findById(id).orElseThrow(() -> ApiException.notFound("Book not found" + id));
    }
    private Reader readerOrThrow(Long id){
        return readers.findById(id).orElseThrow(() -> ApiException.notFound("Reader not found" + id));
    }

    public List<Author> getAuthors(){
        return authors.findAll();
    }
    public Author getAuthorById(Long id){
        return authorOrThrow(id);
    }
    public Author createAuthor(AuthorRequest q){
        return authors.save(new Author(q.fullName(), q.birthYear()));
    }
    public Author updateAuthor(Long id, AuthorRequest q){
        Author a = authorOrThrow(id);
        a.setFullName(q.fullName());
        a.setBirthYear(q.birthYear());
        return authors.save(a);
    }
    public void deleteAuthor(Long id){
        Author a = authorOrThrow(id);

        if(books.existsByAuthorId(id)){
            throw ApiException.conflict("Cannot delete author who has books");
        }
        authors.delete(a);
    }
    public Page<Book> getBooks(
            String title, Long authorId, int page , int size , String sort
    ){
        if(page < 0 || size < 1 || size > 100){
            throw ApiException.badRequest("page must be  >= 0 and size must be 1..100");
        }
        String[] parts = sort.split(",");
        String field = parts[0].trim();

        if(!List.of("id" , "title" , "publishYear" , "isbn").contains(field)){
            throw ApiException.badRequest("Unsupported sort field");
        }
        Sort.Direction direction = parts.length > 1 && parts[1].equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        return books.search(
                title == null || title.isBlank() ? null : title, authorId, PageRequest.of(page, size, Sort.by(direction , field))
        );
    }
    public Book getBookById(Long id){
        return bookOrThrow(id);
    }
    public Book createBook(BookRequest q){
        if(books.existsByIsbn(q.isbn())){
            throw ApiException.conflict("ISBN already exists");
        }
        Book b = new Book();
        b.setTitle(q.title());
        b.setIsbn(q.isbn());
        b.setPublishYear(q.publishYear());
        b.setTotalCopies(q.totalCopies());
        b.setAvailableCopies(q.totalCopies());
        b.setAuthor(authorOrThrow(q.authorId()));

        return books.save(b);
    }
    public Book updateBook(Long id, BookRequest q){
        Book b = bookOrThrow(id);

        if(!b.getIsbn().equals(q.isbn())
        && books.existsByIsbn(q.isbn())){
            throw ApiException.conflict("ISBN already exists");
        }
        int borrowed = b.getTotalCopies() - b.getAvailableCopies();

        if(q.totalCopies() < borrowed){
            throw ApiException.badRequest("totalCopies cannot be less than borrowed copies");
        }
        b.setTitle(q.title());
        b.setIsbn(q.isbn());
        b.setPublishYear(q.publishYear());
        b.setTotalCopies(q.totalCopies());
        b.setAvailableCopies(q.totalCopies() - borrowed);
        b.setAuthor(authorOrThrow(q.authorId()));

        return books.save(b);
    }
    public void deleteBook(Long id) {
        Book b = bookOrThrow(id);

        if(loans.existsByBookIdAndReturnDateIsNull(id)){
            throw ApiException.conflict("Book has active loans");
        }
        books.delete(b);
    }
    public List<Reader > getAllReaders(){
        return readers.findAll();
    }
    public Reader getReaderById(Long id){
        return readerOrThrow(id);
    }
    public Reader createReader(ReaderRequest q){
        if(readers.existsByEmail(q.email())){
            throw ApiException.conflict("Email already exists");
        }
        Reader r = new Reader();
        r.setFullName(q.fullName());
        r.setEmail(q.email());
        r.setPhone(q.phone());

        return readers.save(r);
    }
    public Reader updateReader(Long id, ReaderRequest q){
        Reader r = readerOrThrow(id);

        if(readers.existsByEmailAndIdNot(q.email(), id)){
            throw ApiException.conflict("Email already exists");
        }
        r.setFullName(q.fullName());
        r.setEmail(q.email());
        r.setPhone(q.phone());

        return readers.save(r);
    }
    public void deleteReader(Long id){
        Reader r = readerOrThrow(id);

        if(loans.countByReaderIdAndReturnDateIsNull(id) > 0){
            throw ApiException.conflict("Reader has active loans");

        }
        readers.delete(r);
    }
    public Loan issueBook(LoanRequest q){
        Reader reader = readerOrThrow(q.readerId());
        Book book = bookOrThrow(q.bookId());

        LocalDate today = LocalDate.now();

        if(book.getAvailableCopies() <= 0){
            throw ApiException.conflict("No available copies");
        }
        if(loans.countByReaderIdAndReturnDateIsNull(reader.getId()) >= 3){
            throw ApiException.conflict("Reader has  3 overdue loans");
        }
        if(loans.existsByReaderIdAndReturnDateIsNullAndDueDateBefore(reader.getId(), today)){
            throw ApiException.conflict("Reader has overdue loans");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        books.save(book);

        Loan loan = new Loan();
        loan.setReader(reader);
        loan.setBook(book);
        loan.setLoanDate(today);
        loan.setDueDate(today.plusDays(14));

        return loans.save(loan);

    }
    public Loan returnBook(Long id){
        Loan loan = loans.findById(id).orElseThrow(() -> ApiException.notFound("Loan not found:" + id));
    if(loan.getReturnDate() != null){
        throw ApiException.conflict("Loan already returned");
    }
    loan.setReturnDate(LocalDate.now());

    Book book = loan.getBook();
    book.setAvailableCopies(book.getAvailableCopies() + 1);

    books.save(book);
    return loans.save(loan);

    }
    public List<Loan > getLoans(Long readerId, Boolean active){
        List <Loan> result = readerId == null
                ? loans.findAll()
                : loans.findByReaderId(readerId);
        if(active != null){
            result = result.stream().filter( l -> active == (l.getReturnDate() == null)).toList();
        }
        return result;
    }
    public List<Loan> getOverdueLoans(){
        return loans.findByReturnDateIsNullAndDueDateBefore(LocalDate.now());
    }
}

