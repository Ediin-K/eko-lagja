package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.ekolagja.eko_lagja.complaints.application.port.in.CategoryHasOpenComplaintsException;
import com.ekolagja.eko_lagja.complaints.application.port.in.CategoryNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.ReopenNoteRequiredException;
import com.ekolagja.eko_lagja.complaints.domain.ResponseNotAllowedException;
import com.ekolagja.eko_lagja.complaints.domain.StatusChangeNotAllowedException;

@RestControllerAdvice(assignableTypes = ComplaintController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class ComplaintsExceptionHandler {

	@ExceptionHandler({ ComplaintNotFoundException.class, CategoryNotFoundException.class,
			MethodArgumentTypeMismatchException.class })
	ResponseEntity<ErrorResponse> notFound() {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse.of("NOT_FOUND"));
	}

	@ExceptionHandler(NotAllowedException.class)
	ResponseEntity<ErrorResponse> notAllowed() {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse.of("NOT_ALLOWED"));
	}

	@ExceptionHandler(InvalidComplaintException.class)
	ResponseEntity<ErrorResponse> invalidComplaint(InvalidComplaintException exception) {
		return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_COMPLAINT",
				exception.getField(), exception.getReason().name()));
	}

	@ExceptionHandler(StatusChangeNotAllowedException.class)
	ResponseEntity<ErrorResponse> statusChangeNotAllowed() {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of("STATUS_CHANGE_NOT_ALLOWED"));
	}

	@ExceptionHandler(ReopenNoteRequiredException.class)
	ResponseEntity<ErrorResponse> noteRequired() {
		return ResponseEntity.badRequest().body(new ErrorResponse("NOTE_REQUIRED", "note", null));
	}

	@ExceptionHandler(ResponseNotAllowedException.class)
	ResponseEntity<ErrorResponse> responseNotAllowed(ResponseNotAllowedException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse("RESPONSE_NOT_ALLOWED", null,
				exception.getReason().name()));
	}

	@ExceptionHandler(CategoryHasOpenComplaintsException.class)
	ResponseEntity<ErrorResponse> categoryHasOpenComplaints() {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ErrorResponse("CATEGORY_HAS_OPEN_COMPLAINTS", "departmentId", null));
	}

	@ExceptionHandler(OptimisticLockingFailureException.class)
	ResponseEntity<ErrorResponse> conflict() {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse.of("CONFLICT"));
	}
}
