package com.ekolagja.eko_lagja.complaints.adapter.in.notices;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.service.AccessRules;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;
import com.ekolagja.eko_lagja.notices.application.port.out.ComplaintAccess;

@Component
class ComplaintAccessAdapter implements ComplaintAccess {

	private final Complaints complaints;
	private final ComplaintCategories categories;
	private final CurrentUser currentUser;
	private final AccessRules rules;

	ComplaintAccessAdapter(Complaints complaints, ComplaintCategories categories, CurrentUser currentUser,
			AccessRules rules) {
		this.complaints = complaints;
		this.categories = categories;
		this.currentUser = currentUser;
		this.rules = rules;
	}

	@Override
	public boolean canView(Long userId, Long complaintId) {
		return complaintFor(userId, complaintId)
				.map(complaint -> rules.canView(currentUser, complaint, departmentOf(complaint)))
				.orElse(false);
	}

	@Override
	public boolean canAddPhoto(Long userId, Long complaintId) {
		return complaintFor(userId, complaintId)
				.map(complaint -> rules.canAddPhoto(currentUser, complaint))
				.orElse(false);
	}

	private Optional<Complaint> complaintFor(Long userId, Long complaintId) {
		if (userId == null || complaintId == null || currentUser.id().filter(userId::equals).isEmpty()) {
			return Optional.empty();
		}
		return complaints.findById(complaintId);
	}

	private Long departmentOf(Complaint complaint) {
		return categories.findById(complaint.getCategoryId())
				.map(ComplaintCategory::departmentId)
				.orElse(null);
	}
}
