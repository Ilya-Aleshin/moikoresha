
package com.airtickets.booking;

import com.airtickets.flight.service.FlightException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.Instant;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    public record ErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message
    ) {}

    // Ошибки модуля бронирования
    @ExceptionHandler(BookingException.class)
    ResponseEntity<ErrorResponse> booking(BookingException e) {
        return response(
                e.status().value(),
                e.status().getReasonPhrase(),
                e.getMessage()
        );
    }

    // Ошибки модуля рейсов
    @ExceptionHandler(FlightException.class)
    ResponseEntity<ErrorResponse> flight(FlightException e) {
        return response(
                e.getStatus().value(),
                e.getStatus().getReasonPhrase(),
                e.getMessage()
        );
    }

    // Ошибки валидации DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> validation(
            MethodArgumentNotValidException e
    ) {
        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(x -> x.getField() + ": " + x.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return response(400, "Bad Request", message);
    }

    // Конфликты данных в базе
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorResponse> dataConflict(
            DataIntegrityViolationException e
    ) {
        return response(
                409,
                "Conflict",
                "The request conflicts with existing data"
        );
    }

    // Формирование единого ответа об ошибке
    private ResponseEntity<ErrorResponse> response(
            int status,
            String error,
            String message
    ) {
        return ResponseEntity.status(status).body(
                new ErrorResponse(
                        Instant.now(),
                        status,
                        error,
                        message
                )
        );
    }
}
