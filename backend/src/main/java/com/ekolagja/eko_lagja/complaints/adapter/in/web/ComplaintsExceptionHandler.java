package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;

@RestControllerAdvice(assignableTypes = ComplaintController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class ComplaintsExceptionHandler {

	@ExceptionHandler(NotAllowedException.class)
	ResponseEntity<ErrorResponse> notAllowed() {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse.of("NOT_ALLOWED"));
	}

	@ExceptionHandler(InvalidComplaintException.class)
	ResponseEntity<ErrorResponse> invalidComplaint(InvalidComplaintException exception) {
		return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_COMPLAINT",
				exception.getField(), exception.getReason().name()));
	}
}
