package com.nttdata.bankproduct.exception;

import com.nttdata.bankproduct.dto.response.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleBusinessException(BusinessException exception) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                List.of(exception.getMessage())
        );
    }

    @ExceptionHandler(InvalidOperationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidOperationException(
            InvalidOperationException exception) {

        return buildError(
                HttpStatus.BAD_REQUEST,
                List.of(exception.getMessage())
        );
    }

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleProductNotFoundException(
            ProductNotFoundException exception) {

        return buildError(
                HttpStatus.NOT_FOUND,
                List.of(exception.getMessage())
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleValidationException(
            MethodArgumentNotValidException exception) {

        List<String> messages = exception.getBindingResult()
                .getAllErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .distinct()
                .toList();

        return buildError(HttpStatus.BAD_REQUEST, messages);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiError handleUnexpectedException(Exception exception) {
        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                List.of("An unexpected error occurred")
        );
    }

    private ApiError buildError(
            HttpStatus status,
            List<String> messages) {

        return new ApiError(
                status.value(),
                status.getReasonPhrase(),
                messages,
                LocalDateTime.now()
        );
    }
}
