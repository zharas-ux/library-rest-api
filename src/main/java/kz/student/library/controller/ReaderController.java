package kz.student.library.controller;
import kz.student.library.dto.*;
import kz.student.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/readers")
public class ReaderController {
    private final LibraryService service;
    public ReaderController(LibraryService service){
        this.service = service;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReaderResponse create(@Valid @RequestBody ReaderRequest q){
        return ReaderResponse.from(service.createReader(q));
    }
    @GetMapping
    public List<ReaderResponse> all(){
        return service.getAllReaders().stream().map(ReaderResponse::from).toList();
    }
    @GetMapping("/{id}")
    public ReaderResponse one(@PathVariable Long id){
        return ReaderResponse.from(service.getReaderById(id));
    }
    @PutMapping("/{id}")
    public ReaderResponse update(@PathVariable Long id, @Valid @RequestBody ReaderRequest q){
        return ReaderResponse.from(service.updateReader(id, q));
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        service.deleteReader(id);
    }
}
