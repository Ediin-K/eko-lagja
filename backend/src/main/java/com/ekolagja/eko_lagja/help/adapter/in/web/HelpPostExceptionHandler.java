package com.ekolagja.eko_lagja.help.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonInclude;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.ekolagja.eko_lagja.help.application.port.in.HelpPostNotFoundException;
import com.ekolagja.eko_lagja.help.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.help.domain.HelpPostNotOpenException;
import com.ekolagja.eko_lagja.help.domain.InvalidHelpPostException;
import com.ekolagja.eko_lagja.help.domain.NotPostAuthorException;
import com.ekolagja.eko_lagja.help.domain.ResponseNotAllowedException;
import com.ekolagja.eko_lagja.help.domain.ResponseNotOfferedException;

@RestControllerAdvice(assignableTypes = HelpPostController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
class HelpPostExceptionHandler {

	@ExceptionHandler({ NotAllowedException.class, NotPostAuthorException.class })
	ResponseEntity<ErrorResponse> notAllowed() {
		return error(HttpStatus.FORBIDDEN, "NOT_ALLOWED", null);
	}

	@ExceptionHandler(HelpPostNotFoundException.class)
	ResponseEntity<ErrorResponse> notFound() {
		return error(HttpStatus.NOT_FOUND, "NOT_FOUND", null);
	}

	@ExceptionHandler(InvalidHelpPostException.class)
	ResponseEntity<ErrorResponse> invalidHelpPost(InvalidHelpPostException ex) {
		return error(HttpStatus.BAD_REQUEST, "INVALID_HELP_POST", ex.getField());
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ResponseEntity<ErrorResponse> invalidArgument(MethodArgumentTypeMismatchException ex) {
		if ("id".equals(ex.getName()) || "responseId".equals(ex.getName())) {
			return notFound();
		}
		return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", ex.getName());
	}

	@ExceptionHandler({ IllegalArgumentException.class, HttpMessageNotReadableException.class })
	ResponseEntity<ErrorResponse> invalidRequest() {
		return error(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", null);
	}

	@ExceptionHandler(HelpPostNotOpenException.class)
	ResponseEntity<ErrorResponse> notOpen() {
		return error(HttpStatus.CONFLICT, "HELP_POST_NOT_OPEN", null);
	}

	@ExceptionHandler(ResponseNotAllowedException.class)
	ResponseEntity<ErrorResponse> responseNotAllowed() {
		return error(HttpStatus.CONFLICT, "RESPONSE_NOT_ALLOWED", null);
	}

	@ExceptionHandler(ResponseNotOfferedException.class)
	ResponseEntity<ErrorResponse> responseNotOffered() {
		return error(HttpStatus.CONFLICT, "RESPONSE_NOT_OFFERED", null);
	}

	@ExceptionHandler({ ConcurrencyFailureException.class, DataIntegrityViolationException.class })
	ResponseEntity<ErrorResponse> conflict() {
		return error(HttpStatus.CONFLICT, "CONFLICT", null);
	}

	private static ResponseEntity<ErrorResponse> error(HttpStatus status, String code, String field) {
		return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).body(new ErrorResponse(code, field));
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	record ErrorResponse(String error, String field) {
	}
}
