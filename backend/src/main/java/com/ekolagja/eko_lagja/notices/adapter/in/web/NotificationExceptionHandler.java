package com.ekolagja.eko_lagja.notices.adapter.in.web;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ekolagja.eko_lagja.notices.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.notices.application.port.in.NotificationNotFoundException;

@RestControllerAdvice(assignableTypes = NotificationController.class)
class NotificationExceptionHandler {

	@ExceptionHandler(NotAllowedException.class)
	ResponseEntity<Map<String, String>> notAllowed() {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "NOT_ALLOWED"));
	}

	@ExceptionHandler(NotificationNotFoundException.class)
	ResponseEntity<Map<String, String>> notFound() {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "NOT_FOUND"));
	}
}
