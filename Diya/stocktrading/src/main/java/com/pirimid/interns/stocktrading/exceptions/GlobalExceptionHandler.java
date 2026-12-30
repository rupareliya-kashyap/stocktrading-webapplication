package com.pirimid.interns.stocktrading.exceptions;

import com.pirimid.interns.stocktrading.DTO.error.ErrorResponseDTO;
import com.pirimid.interns.stocktrading.exceptions.stock.StockAlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.stock.StockNotFoundException;
import com.pirimid.interns.stocktrading.exceptions.user.UserAlreadyExistsException;
import com.pirimid.interns.stocktrading.exceptions.user.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({UserNotFoundException.class, StockNotFoundException.class})
    public ResponseEntity<ErrorResponseDTO> handleUserNotFound(RuntimeException exception, HttpServletRequest request)
    {
        return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler({UserAlreadyExistsException.class, StockAlreadyExistsException.class})
    public ResponseEntity<ErrorResponseDTO> handleUserAlreadyExists(RuntimeException exception, HttpServletRequest request)
    {
        return buildErrorResponse(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request");

        return buildErrorResponse(HttpStatus.BAD_REQUEST, message, request);
    }


    private ResponseEntity<ErrorResponseDTO> buildErrorResponse(HttpStatus status, String message, HttpServletRequest request)
    {
        ErrorResponseDTO response = new ErrorResponseDTO(Instant.now(), status.value(), status.getReasonPhrase(),
                message, request.getRequestURI());

        return ResponseEntity.status(status).body(response);
    }
}
