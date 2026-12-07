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
import com.ekolagja.eko_lagja.complaints.application.port.in.ManageComplaintCategoriesUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.RespondToComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

@RestController
@RequestMapping("/api")
class ComplaintController {

	private final SubmitComplaintUseCase submitComplaint;
	private final ChangeStatusUseCase changeStatus;
	private final ListComplaintsUseCase listComplaints;
	private final GetComplaintUseCase getComplaint;
	private final AssignComplaintUseCase assignComplaint;
	private final RespondToComplaintUseCase respondToComplaint;
	private final AddInternalNoteUseCase addInternalNote;
	private final ManageComplaintCategoriesUseCase manageCategories;

	ComplaintController(SubmitComplaintUseCase submitComplaint, ChangeStatusUseCase changeStatus,
			ListComplaintsUseCase listComplaints, GetComplaintUseCase getComplaint,
			AssignComplaintUseCase assignComplaint, RespondToComplaintUseCase respondToComplaint,
			AddInternalNoteUseCase addInternalNote, ManageComplaintCategoriesUseCase manageCategories) {
		this.submitComplaint = submitComplaint;
		this.changeStatus = changeStatus;
		this.listComplaints = listComplaints;
		this.getComplaint = getComplaint;
		this.assignComplaint = assignComplaint;
		this.respondToComplaint = respondToComplaint;
		this.addInternalNote = addInternalNote;
		this.manageCategories = manageCategories;
	}

	@PostMapping("/complaints")
	@ResponseStatus(HttpStatus.CREATED)
	CreatedId submit(@RequestBody SubmitComplaintRequest request) {
		return new CreatedId(submitComplaint.submitComplaint(request.toCommand()));
	}

	@GetMapping("/complaints")
	ComplaintPageResponse list(@RequestParam(required = false) String status,
			@RequestParam(required = false) String page, @RequestParam(required = false) String size) {
		return ComplaintPageResponse.from(listComplaints.listComplaints(statusFilter(status),
				number(page, "page", 0), number(size, "size", ListComplaintsUseCase.DEFAULT_PAGE_SIZE)));
	}

	@GetMapping("/complaints/{id}")
	ComplaintDetailsResponse get(@PathVariable Long id) {
		return ComplaintDetailsResponse.from(getComplaint.getComplaint(id));
	}

	@PatchMapping("/complaints/{id}/status")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void changeStatus(@PathVariable Long id, @RequestBody ChangeStatusRequest request) {
		changeStatus.changeStatus(id, request.newStatus(), request.note());
	}

	@PutMapping("/complaints/{id}/official")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void assign(@PathVariable Long id, @RequestBody AssignOfficialRequest request) {
		assignComplaint.assignComplaint(id, request.officialId());
	}

	@PostMapping("/complaints/{id}/response")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void respond(@PathVariable Long id, @RequestBody TextRequest request) {
		respondToComplaint.respondToComplaint(id, request.text());
	}

	@PostMapping("/complaints/{id}/notes")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void addNote(@PathVariable Long id, @RequestBody TextRequest request) {
		addInternalNote.addInternalNote(id, request.text());
	}

	@GetMapping("/complaint-categories")
	List<CategoryResponse> categories() {
		return manageCategories.listCategories().stream()
				.map(CategoryResponse::from)
				.toList();
	}

	@PostMapping("/complaint-categories")
	@ResponseStatus(HttpStatus.CREATED)
	CreatedId createCategory(@RequestBody CategoryRequest request) {
		return new CreatedId(manageCategories.createCategory(request.name(), request.description(),
				request.departmentId()));
	}

	@PutMapping("/complaint-categories/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void updateCategory(@PathVariable Long id, @RequestBody CategoryRequest request) {
		manageCategories.updateCategory(id, request.name(), request.description(), request.departmentId());
	}

	@GetMapping("/complaint-categories/departments")
	List<ManageComplaintCategoriesUseCase.Department> departments() {
		return manageCategories.listDepartments();
	}

	private static int number(String value, String field, int fallback) {
		if (value == null || value.isBlank()) {
			return fallback;
		}
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException e) {
			throw new InvalidComplaintException(field, Reason.INVALID);
		}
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
