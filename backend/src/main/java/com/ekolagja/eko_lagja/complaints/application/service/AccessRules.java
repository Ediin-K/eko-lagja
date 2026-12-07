package com.ekolagja.eko_lagja.complaints.application.service;

import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.domain.Complaint;

public class AccessRules {

	public boolean canView(CurrentUser user, Complaint complaint, Long departmentId) {
		return isSubmitter(user, complaint) || canHandle(user, departmentId);
	}

	public boolean canHandle(CurrentUser user, Long departmentId) {
		return user.isOfficial() && departmentId != null
				&& user.departmentId().filter(departmentId::equals).isPresent();
	}

	public boolean canAddPhoto(CurrentUser user, Complaint complaint) {
		return isSubmitter(user, complaint) && !complaint.getStatus().isClosed();
	}

	public boolean canManageCategories(CurrentUser user) {
		return user.id().isPresent() && user.isAdministrator();
	}

	private static boolean isSubmitter(CurrentUser user, Complaint complaint) {
		return !user.isOfficial() && !user.isAdministrator()
				&& user.id().filter(id -> id.equals(complaint.getResidentId())).isPresent();
	}
}
