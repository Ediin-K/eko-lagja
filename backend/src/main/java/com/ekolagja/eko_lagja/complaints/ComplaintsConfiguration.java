package com.ekolagja.eko_lagja.complaints;

import java.time.Clock;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ekolagja.eko_lagja.complaints.application.port.out.AttachmentStorage;
import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.port.out.DepartmentDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.NeighbourhoodDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.complaints.application.port.out.ResponsibleStaff;
import com.ekolagja.eko_lagja.complaints.application.service.AccessRules;
import com.ekolagja.eko_lagja.complaints.application.service.ComplaintPhotoService;
import com.ekolagja.eko_lagja.complaints.application.service.ComplaintService;

@Configuration
class ComplaintsConfiguration {

	private final Clock clock = Clock.systemUTC();

	@Bean
	ComplaintService complaintService(Complaints complaints, ComplaintCategories categories,
			NeighbourhoodDirectory neighbourhoods, ResidentDirectory residents, ResponsibleStaff responsibleStaff,
			DepartmentDirectory departments, CurrentUser currentUser, AccessRules accessRules,
			ApplicationEventPublisher events) {
		return new ComplaintService(complaints, categories, neighbourhoods, residents, responsibleStaff,
				departments, currentUser, accessRules, events, clock);
	}

	@Bean
	ComplaintPhotoService complaintPhotoService(Complaints complaints, ComplaintCategories categories,
			AttachmentStorage storage, CurrentUser currentUser, AccessRules accessRules) {
		return new ComplaintPhotoService(complaints, categories, storage, currentUser, accessRules);
	}

	@Bean
	AccessRules accessRules() {
		return new AccessRules();
	}
}
