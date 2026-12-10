package kz.student.library.controller;
import kz.student.library.dto.*;
import kz.student.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/books")
public class BookController {
        private final LibraryService service;

        public BookController(LibraryService service){
            this.service = service;
        }
        @PostMapping
        @ResponseStatus(HttpStatus.CREATED)
        public BookResponse create(@Valid @RequestBody BookRequest q){
            return BookResponse.from(service.createBook(q));
        }
        @GetMapping
        public Page<BookResponse> all(
                @RequestParam(required = false) String title,
                @RequestParam(required = false) Long authorId,
                @RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "10") int size,
                @RequestParam(defaultValue =  "id,asc") String sort
        ){
            return service.getBooks(title, authorId , page, size, sort).map(BookResponse:: from);

        }
        @GetMapping("/{id}")
        public BookResponse one(@PathVariable Long id){
            return BookResponse.from(service.getBookById(id));
        }
        @PutMapping("/{id}")
        public BookResponse update ( @PathVariable Long id,@Valid  @RequestBody BookRequest q){
            return BookResponse.from(service.updateBook(id, q));
        }
        @DeleteMapping("/{id}")
        @ResponseStatus(HttpStatus.NO_CONTENT)
        public void delete(@PathVariable Long id){
            service.deleteBook(id);
        }
    }

