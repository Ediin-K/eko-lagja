package com.ekolagja.eko_lagja.polls.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;

import com.ekolagja.eko_lagja.polls.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollConflictException;
import com.ekolagja.eko_lagja.polls.application.port.in.PollNotFoundException;

@RestControllerAdvice(assignableTypes = PollController.class)
class PollsExceptionHandler {
    @ExceptionHandler(PollNotFoundException.class)
    ResponseEntity<ErrorResponse> notFound() { return error(HttpStatus.NOT_FOUND, "NOT_FOUND"); }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ErrorResponse> invalidIdentifier() { return error(HttpStatus.BAD_REQUEST, "INVALID_INPUT"); }

    @ExceptionHandler(NotAllowedException.class)
    ResponseEntity<ErrorResponse> forbidden() { return error(HttpStatus.FORBIDDEN, "NOT_ALLOWED"); }

    @ExceptionHandler(PollConflictException.class)
    ResponseEntity<ErrorResponse> conflict(PollConflictException exception) {
        return error(HttpStatus.CONFLICT, exception.code());
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class})
    ResponseEntity<ErrorResponse> invalidInput() { return error(HttpStatus.BAD_REQUEST, "INVALID_INPUT"); }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String code) {
        return ResponseEntity.status(status).body(new ErrorResponse(code));
    }
}
