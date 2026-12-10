package kz.student.library.controller;
import kz.student.library.dto.*;
import kz.student.library.entity.Author;
import kz.student.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/authors")
public class AuthorController {
    private final LibraryService service;

    public AuthorController(LibraryService service){
        this.service = service;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuthorResponse create(@Valid @RequestBody AuthorRequest q){
        return AuthorResponse.from(service.createAuthor(q));
    }
    @GetMapping
    public List<AuthorResponse> all(){
        return service.getAuthors().stream().map(AuthorResponse::from).toList();
    }
    @GetMapping("/{id}")
    public AuthorResponse one(@PathVariable Long id){
        return AuthorResponse.from(service.getAuthorById(id));
    }
    @PutMapping("/{id}")
    public AuthorResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AuthorRequest q){
        return AuthorResponse.from(service.updateAuthor(id, q));
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        service.deleteAuthor(id);
    }
}
