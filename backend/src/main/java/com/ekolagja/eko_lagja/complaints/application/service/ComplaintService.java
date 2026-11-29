package com.ekolagja.eko_lagja.complaints.application.service;

import java.time.Clock;
import java.util.Optional;

import com.ekolagja.eko_lagja.complaints.application.port.in.NotAllowedException;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintCommand;
import com.ekolagja.eko_lagja.complaints.application.port.in.SubmitComplaintUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.port.out.NeighbourhoodDirectory;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException;
import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

public class ComplaintService implements SubmitComplaintUseCase {

	private final Complaints complaints;
	private final ComplaintCategories categories;
	private final NeighbourhoodDirectory neighbourhoods;
	private final CurrentUser currentUser;
	private final Clock clock;

	public ComplaintService(Complaints complaints, ComplaintCategories categories,
			NeighbourhoodDirectory neighbourhoods, CurrentUser currentUser, Clock clock) {
		this.complaints = complaints;
		this.categories = categories;
		this.neighbourhoods = neighbourhoods;
		this.currentUser = currentUser;
		this.clock = clock;
	}

	@Override
	public Long submitComplaint(SubmitComplaintCommand command) {
		Long residentId = currentResidentId();
		requireGiven(command.categoryId(), "categoryId");
		requireGiven(command.neighbourhoodId(), "neighbourhoodId");
		Complaint complaint = Complaint.submit(command.title(), command.description(), command.address(),
				command.latitude(), command.longitude(), residentId, command.categoryId(),
				command.neighbourhoodId(), clock.instant());
		if (categories.findById(command.categoryId()).isEmpty()) {
			throw new InvalidComplaintException("categoryId", Reason.UNKNOWN);
		}
		if (!neighbourhoods.exists(command.neighbourhoodId())) {
			throw new InvalidComplaintException("neighbourhoodId", Reason.UNKNOWN);
		}
		return complaints.save(complaint).getId();
	}

	private Long currentResidentId() {
		Optional<Long> id = currentUser.id();
		if (id.isEmpty() || currentUser.isOfficial() || currentUser.isAdministrator()) {
			throw new NotAllowedException("only a logged-in resident can submit a complaint");
		}
		return id.get();
	}

	private static void requireGiven(Long id, String field) {
		if (id == null) {
			throw new InvalidComplaintException(field, Reason.MISSING);
		}
	}
}
