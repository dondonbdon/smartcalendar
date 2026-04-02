package dev.bti.smart_calendar.common.api;

import dev.bti.smart_calendar.common.dto.ErrorResponse;
import dev.bti.smart_calendar.common.exceptions.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleApiException(ApiException ex) {
        log.error("API Exception: {} - {}", ex.getCode(), ex.getMessage());
        return Mono.just(ResponseEntity.status(ex.getStatus()).body(
                ErrorResponse.builder()
                        .success(false)
                        .message(ex.getMessage())
                        .errorCode(ex.getCode())
                        .errors(Collections.singletonList(ex.getMessage()))
                        .build()
        ));
    }

    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ErrorResponse>> handleGenericException(Exception ex) {
        log.error("Unhandled Exception: ", ex);
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ErrorResponse.builder()
                        .success(false)
                        .message("An unexpected internal server error occurred.")
                        .errorCode("INTERNAL_SERVER_ERROR")
                        .errors(Collections.singletonList(ex.getMessage()))
                        .build()
        ));
    }
}