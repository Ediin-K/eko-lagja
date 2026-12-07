package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.complaints.application.port.in.AddInternalNoteUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.AssignComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ChangeStatusUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.GetComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ListComplaintsUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.RespondToComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

@RestController
@RequestMapping("/api/complaints")
class ComplaintController {

	private final SubmitComplaintUseCase submitComplaint;
	private final ChangeStatusUseCase changeStatus;
	private final ListComplaintsUseCase listComplaints;
	private final GetComplaintUseCase getComplaint;
	private final AssignComplaintUseCase assignComplaint;
	private final RespondToComplaintUseCase respondToComplaint;
	private final AddInternalNoteUseCase addInternalNote;

	ComplaintController(SubmitComplaintUseCase submitComplaint, ChangeStatusUseCase changeStatus,
			ListComplaintsUseCase listComplaints, GetComplaintUseCase getComplaint,
			AssignComplaintUseCase assignComplaint, RespondToComplaintUseCase respondToComplaint,
			AddInternalNoteUseCase addInternalNote) {
		this.submitComplaint = submitComplaint;
		this.changeStatus = changeStatus;
		this.listComplaints = listComplaints;
		this.getComplaint = getComplaint;
		this.assignComplaint = assignComplaint;
		this.respondToComplaint = respondToComplaint;
		this.addInternalNote = addInternalNote;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	CreatedId submit(@RequestBody SubmitComplaintRequest request) {
		return new CreatedId(submitComplaint.submitComplaint(request.toCommand()));
	}

	@GetMapping
	List<ComplaintSummaryResponse> list(@RequestParam(required = false) String status) {
		return listComplaints.listComplaints(statusFilter(status)).stream()
				.map(ComplaintSummaryResponse::from)
				.toList();
	}

	@GetMapping("/{id}")
	ComplaintDetailsResponse get(@PathVariable Long id) {
		return ComplaintDetailsResponse.from(getComplaint.getComplaint(id));
	}

	@PatchMapping("/{id}/status")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void changeStatus(@PathVariable Long id, @RequestBody ChangeStatusRequest request) {
		changeStatus.changeStatus(id, request.newStatus(), request.note());
	}

	@PutMapping("/{id}/official")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void assign(@PathVariable Long id, @RequestBody AssignOfficialRequest request) {
		assignComplaint.assignComplaint(id, request.officialId());
	}

	@PostMapping("/{id}/response")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void respond(@PathVariable Long id, @RequestBody TextRequest request) {
		respondToComplaint.respondToComplaint(id, request.text());
	}

	@PostMapping("/{id}/notes")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void addNote(@PathVariable Long id, @RequestBody TextRequest request) {
		addInternalNote.addInternalNote(id, request.text());
	}

	private static ComplaintStatus statusFilter(String status) {
		if (status == null || status.isBlank()) {
			return null;
		}
		try {
			return ComplaintStatus.valueOf(status);
		} catch (IllegalArgumentException e) {
			throw new InvalidComplaintException("status", Reason.UNKNOWN);
		}
	}
}
