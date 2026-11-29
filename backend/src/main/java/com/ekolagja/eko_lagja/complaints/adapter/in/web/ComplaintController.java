package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintUseCase;

@RestController
@RequestMapping("/api/complaints")
class ComplaintController {

	private final SubmitComplaintUseCase submitComplaint;

	ComplaintController(SubmitComplaintUseCase submitComplaint) {
		this.submitComplaint = submitComplaint;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	CreatedId submit(@RequestBody SubmitComplaintRequest request) {
		return new CreatedId(submitComplaint.submitComplaint(request.toCommand()));
	}
}
