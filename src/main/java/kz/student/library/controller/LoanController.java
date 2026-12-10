package kz.student.library.controller;
import kz.student.library.dto.*;
import kz.student.library.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/loans")
public class LoanController {
    private final LibraryService libraryService;
    public LoanController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public  LoanResponse issue(@Valid @RequestBody LoanRequest  q){
        return LoanResponse.from(libraryService.issueBook(q));
    }
    @PostMapping("/{id}/return")
    public LoanResponse giveBack(@PathVariable Long id){
        return LoanResponse.from(libraryService.returnBook(id));
    }
    @GetMapping
    public List<LoanResponse> all(
            @RequestParam(required = false) Long readerId,
            @RequestParam(required = false) Boolean active
    ){
        return libraryService.getLoans(readerId, active).stream().map(LoanResponse::from).toList();
    }
    @GetMapping("/overdue")
    public List<LoanResponse> overdue(){
        return libraryService.getOverdueLoans().stream().map(LoanResponse::from).toList();
    }
}
