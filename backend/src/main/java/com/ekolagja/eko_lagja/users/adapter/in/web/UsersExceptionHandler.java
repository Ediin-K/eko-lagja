package com.ekolagja.eko_lagja.users.adapter.in.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ekolagja.eko_lagja.users.application.port.in.EmailTakenException;
import com.ekolagja.eko_lagja.users.application.port.in.InvalidCredentialsException;
import com.ekolagja.eko_lagja.users.application.port.in.TooManyAttemptsException;
import com.ekolagja.eko_lagja.users.domain.InvalidUserException;

@RestControllerAdvice(assignableTypes = AuthController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class UsersExceptionHandler {

	@ExceptionHandler(InvalidUserException.class)
	ResponseEntity<ErrorResponse> invalid(InvalidUserException exception) {
		return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_REGISTRATION", exception.getField(),
				exception.getReason().name()));
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<ErrorResponse> unreadable() {
		return ResponseEntity.badRequest().body(ErrorResponse.of("INVALID_REQUEST"));
	}

	@ExceptionHandler(EmailTakenException.class)
	ResponseEntity<ErrorResponse> emailTaken() {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of("EMAIL_TAKEN"));
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	ResponseEntity<ErrorResponse> invalidCredentials() {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ErrorResponse.of("INVALID_CREDENTIALS"));
	}

	@ExceptionHandler(TooManyAttemptsException.class)
	ResponseEntity<ErrorResponse> tooMany() {
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ErrorResponse.of("TOO_MANY_ATTEMPTS"));
	}
}
