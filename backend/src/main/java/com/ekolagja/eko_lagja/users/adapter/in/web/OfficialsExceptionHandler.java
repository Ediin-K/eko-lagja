package com.ekolagja.eko_lagja.users.adapter.in.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ekolagja.eko_lagja.users.application.port.in.EmailTakenException;
import com.ekolagja.eko_lagja.users.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.users.domain.InvalidUserException;

@RestControllerAdvice(assignableTypes = OfficialsController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class OfficialsExceptionHandler {

	@ExceptionHandler(NotAllowedException.class)
	ResponseEntity<ErrorResponse> notAllowed() {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse.of("NOT_ALLOWED"));
	}

	@ExceptionHandler(InvalidUserException.class)
	ResponseEntity<ErrorResponse> invalid(InvalidUserException exception) {
		return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_OFFICIAL", exception.getField(),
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
}
