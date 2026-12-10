package kz.student.library.exception;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, Object>> api(ApiException ex, HttpServletRequest req) {
        return body(
                ex.getStatus(),
                ex.getMessage(),
                req.getRequestURI()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> api(MethodArgumentNotValidException ex, HttpServletRequest req) {

        String msg = ex.getBindingResult().getFieldErrors().stream().map(e -> e.getField() + ":" + e.getDefaultMessage()).findFirst().orElse("Validation error");

        return body(HttpStatus.BAD_REQUEST, msg, req.getRequestURI());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> api(DataIntegrityViolationException ex, HttpServletRequest req) {

        return body(HttpStatus.CONFLICT,
                "Database constraint violation",
                req.getRequestURI());
    }

        private ResponseEntity<Map<String, Object>> body (
                HttpStatus status,
                String message,
                String path
        ){
            Map<String, Object> result = new LinkedHashMap<>();

            result.put("timestamp", Instant.now());
            result.put("status", status.value());
            result.put("error", status.getReasonPhrase());
            result.put("message", message);
            result.put("path", path);

            return ResponseEntity.status(status).body(result);
        }
    }


