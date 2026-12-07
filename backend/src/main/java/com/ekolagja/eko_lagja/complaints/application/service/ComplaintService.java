package com.ekolagja.eko_lagja.complaints.application.service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.application.port.in.AddInternalNoteUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.AssignComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.CategoryNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.ChangeStatusUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.InternalNoteDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.Official;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintDetails.StaffDetails;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintNotFoundException;
import com.ekolagja.eko_lagja.complaints.application.port.in.ComplaintSummary;
import com.ekolagja.eko_lagja.complaints.application.port.in.GetComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ListComplaintsUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.ManageComplaintCategoriesUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.RespondToComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintCommand;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.port.out.DepartmentDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.NeighbourhoodDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.ResponsibleStaff;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;
import com.ekolagja.eko_lagja.complaints.domain.InternalNote;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;
import com.ekolagja.eko_lagja.complaints.domain.StatusChange;
import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;

public class ComplaintService
		implements SubmitComplaintUseCase, ChangeStatusUseCase, ListComplaintsUseCase, GetComplaintUseCase,
		AssignComplaintUseCase, RespondToComplaintUseCase, AddInternalNoteUseCase, ManageComplaintCategoriesUseCase {

	private final Complaints complaints;
	private final ComplaintCategories categories;
	private final NeighbourhoodDirectory neighbourhoods;
	private final ResidentDirectory residents;
	private final ResponsibleStaff responsibleStaff;
	private final DepartmentDirectory departments;
	private final CurrentUser currentUser;
	private final AccessRules rules;
	private final ApplicationEventPublisher events;
	private final Clock clock;

	public ComplaintService(Complaints complaints, ComplaintCategories categories,
			NeighbourhoodDirectory neighbourhoods, ResidentDirectory residents, ResponsibleStaff responsibleStaff,
			DepartmentDirectory departments, CurrentUser currentUser, AccessRules rules,
			ApplicationEventPublisher events, Clock clock) {
		this.complaints = complaints;
		this.categories = categories;
		this.neighbourhoods = neighbourhoods;
		this.residents = residents;
		this.responsibleStaff = responsibleStaff;
		this.departments = departments;
		this.currentUser = currentUser;
		this.rules = rules;
		this.events = events;
		this.clock = clock;
	}

	@Override
	public Long submitComplaint(SubmitComplaintCommand command) {
		Long residentId = currentResidentId();
		requireGiven(command.categoryId(), "categoryId");
		requireGiven(command.neighbourhoodId(), "neighbourhoodId");
		Complaint complaint = Complaint.submit(command.title(), command.description(), command.address(),
				command.latitude(), command.longitude(), residentId, command.categoryId(),
				command.neighbourhoodId(), now());
		if (categories.findById(command.categoryId()).isEmpty()) {
			throw new InvalidComplaintException("categoryId", Reason.UNKNOWN);
		}
		if (!neighbourhoods.exists(command.neighbourhoodId())) {
			throw new InvalidComplaintException("neighbourhoodId", Reason.UNKNOWN);
		}
		return complaints.save(complaint).getId();
	}

	@Override
	@Transactional
	public void changeStatus(Long complaintId, ComplaintStatus newStatus, String note) {
		Complaint complaint = findComplaint(complaintId);
		requireHandling(complaint, departmentOf(complaint));
		StatusChange change = complaint.changeStatus(newStatus, note, now());
		complaints.save(complaint);
		events.publishEvent(new ComplaintStatusChanged(complaint.getId(), complaint.getResidentId(),
				change.fromStatus().name(), change.toStatus().name(), change.changedAt()));
	}

	@Override
	@Transactional
	public void assignComplaint(Long complaintId, Long officialId) {
		Complaint complaint = findComplaint(complaintId);
		Long departmentId = departmentOf(complaint);
		requireHandling(complaint, departmentId);
		requireGiven(officialId, "officialId");
		if (!responsibleStaff.covers(officialId, departmentId, complaint.getNeighbourhoodId())) {
			throw new InvalidComplaintException("officialId", Reason.INVALID);
		}
		complaint.assignTo(officialId);
		complaints.save(complaint);
	}

	@Override
	@Transactional
	public void respondToComplaint(Long complaintId, String text) {
		Complaint complaint = findComplaint(complaintId);
		requireHandling(complaint, departmentOf(complaint));
		complaint.respond(text, now());
		complaints.save(complaint);
	}

	@Override
	@Transactional
	public void addInternalNote(Long complaintId, String text) {
		Complaint complaint = findComplaint(complaintId);
		requireHandling(complaint, departmentOf(complaint));
		Long authorId = currentUser.id()
				.orElseThrow(() -> new NotAllowedException("an internal note needs a known author"));
		complaint.addInternalNote(text, authorId, now());
		complaints.save(complaint);
	}

	@Override
	public List<ComplaintSummary> listComplaints(ComplaintStatus status) {
		List<Complaint> found;
		if (currentUser.isOfficial()) {
			Long departmentId = currentUser.departmentId()
					.orElseThrow(() -> new NotAllowedException("an official without a department has no queue"));
			List<Long> categoryIds = categories.findByDepartment(departmentId).stream()
					.map(ComplaintCategory::id)
					.toList();
			found = complaints.findByCategories(categoryIds, status);
		} else {
			found = complaints.findByResident(currentResidentId(), status);
		}
		return found.stream().map(ComplaintService::summaryOf).toList();
	}

	@Override
	public ComplaintDetails getComplaint(Long complaintId) {
		Complaint complaint = findComplaint(complaintId);
		Long departmentId = departmentOf(complaint);
		if (!rules.canView(currentUser, complaint, departmentId)) {
			throw new ComplaintNotFoundException(complaintId);
		}
		StaffDetails staff = rules.canHandle(currentUser, departmentId)
				? staffDetailsOf(complaint, departmentId)
				: null;
		Official assignedOfficial = Optional.ofNullable(complaint.getAssignedOfficialId())
				.map(this::officialOf)
				.orElse(null);
		return new ComplaintDetails(complaint.getId(), complaint.getTitle(), complaint.getDescription(),
				complaint.getStatus(), complaint.getCategoryId(), complaint.getNeighbourhoodId(),
				complaint.getAddress(), complaint.getLatitude(), complaint.getLongitude(),
				complaint.getSubmittedAt(), complaint.getStatusChanges(), assignedOfficial,
				complaint.getOfficialResponse(), staff);
	}

	@Override
	@Transactional
	public Long createCategory(String name, String description, Long departmentId) {
		requireCategoryManager();
		ComplaintCategory category = ComplaintCategory.create(name, description, departmentId);
		requireDepartment(departmentId);
		return categories.save(category).id();
	}

	@Override
	@Transactional
	public void updateCategory(Long categoryId, String name, String description, Long departmentId) {
		requireCategoryManager();
		ComplaintCategory category = categories.findById(categoryId)
				.orElseThrow(() -> new CategoryNotFoundException(categoryId));
		category.update(name, description, departmentId);
		requireDepartment(departmentId);
		categories.save(category);
	}

	@Override
	public List<ComplaintCategory> listCategories() {
		if (currentUser.id().isEmpty()) {
			throw new NotAllowedException("only a logged-in user can see the categories");
		}
		return categories.findAll();
	}

	@Override
	public List<Department> listDepartments() {
		requireCategoryManager();
		return departments.ids().stream()
				.map(id -> new Department(id, departments.nameOf(id)))
				.toList();
	}

	private void requireCategoryManager() {
		if (!rules.canManageCategories(currentUser)) {
			throw new NotAllowedException("only the administrator manages categories");
		}
	}

	private void requireDepartment(Long departmentId) {
		if (!departments.exists(departmentId)) {
			throw new InvalidComplaintException("departmentId", Reason.UNKNOWN);
		}
	}

	private StaffDetails staffDetailsOf(Complaint complaint, Long departmentId) {
		List<InternalNoteDetails> notes = complaint.getInternalNotes().stream()
				.map(this::noteDetailsOf)
				.toList();
		List<Official> assignable = responsibleStaff.officialsFor(departmentId, complaint.getNeighbourhoodId())
				.stream()
				.sorted()
				.map(this::officialOf)
				.toList();
		return new StaffDetails(residents.nameOf(complaint.getResidentId()), notes, assignable);
	}

	private InternalNoteDetails noteDetailsOf(InternalNote note) {
		return new InternalNoteDetails(note.text(), note.createdAt(), officialOf(note.authorId()));
	}

	private Official officialOf(Long officialId) {
		return new Official(officialId, responsibleStaff.nameOf(officialId));
	}

	private void requireHandling(Complaint complaint, Long departmentId) {
		if (!rules.canView(currentUser, complaint, departmentId)) {
			throw new ComplaintNotFoundException(complaint.getId());
		}
		if (!rules.canHandle(currentUser, departmentId)) {
			throw new NotAllowedException("only staff of the handling department can do this");
		}
	}

	private Complaint findComplaint(Long complaintId) {
		return Optional.ofNullable(complaintId)
				.flatMap(complaints::findById)
				.orElseThrow(() -> new ComplaintNotFoundException(complaintId));
	}

	private Long currentResidentId() {
		Optional<Long> id = currentUser.id();
		if (id.isEmpty() || currentUser.isOfficial() || currentUser.isAdministrator()) {
			throw new NotAllowedException("only a logged-in resident can do this");
		}
		return id.get();
	}

	private static ComplaintSummary summaryOf(Complaint complaint) {
		return new ComplaintSummary(complaint.getId(), complaint.getTitle(), complaint.getStatus(),
				complaint.getCategoryId(), complaint.getAddress(), complaint.getSubmittedAt());
	}

	private Long departmentOf(Complaint complaint) {
		return categories.findById(complaint.getCategoryId())
				.map(ComplaintCategory::departmentId)
				.orElse(null);
	}

	private Instant now() {
		return clock.instant().truncatedTo(ChronoUnit.MICROS);
	}

	private static void requireGiven(Long id, String field) {
		if (id == null) {
			throw new InvalidComplaintException(field, Reason.MISSING);
		}
	}
}
