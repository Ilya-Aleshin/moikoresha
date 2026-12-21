package com.airtickets.booking;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErrorResponse(Instant timestamp,int status,String error,String message) {}
    @ExceptionHandler(BookingException.class)
    ResponseEntity<ErrorResponse> booking(BookingException e) { return response(e.status().value(),e.status().getReasonPhrase(),e.getMessage()); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e) {
        String message=e.getBindingResult().getFieldErrors().stream().map(x -> x.getField()+": "+x.getDefaultMessage()).collect(Collectors.joining("; "));
        return response(400,"Bad Request",message);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> dataConflict(DataIntegrityViolationException e) {
        return response(409, "Conflict", "The request conflicts with existing data");
    }
    private ResponseEntity<ErrorResponse> response(int status,String error,String message) { return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(),status,error,message)); }
}
