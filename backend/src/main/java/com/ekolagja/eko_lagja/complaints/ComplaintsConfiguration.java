package com.ekolagja.eko_lagja.complaints;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.application.port.out.Complaints;
import com.ekolagja.eko_lagja.complaints.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.complaints.application.port.out.NeighbourhoodDirectory;
import com.ekolagja.eko_lagja.complaints.application.service.AccessRules;
import com.ekolagja.eko_lagja.complaints.application.service.ComplaintService;

@Configuration
class ComplaintsConfiguration {

	private final Clock clock = Clock.systemUTC();

	@Bean
	ComplaintService complaintService(Complaints complaints, ComplaintCategories categories,
			NeighbourhoodDirectory neighbourhoods, CurrentUser currentUser) {
		return new ComplaintService(complaints, categories, neighbourhoods, currentUser, clock);
	}

	@Bean
	AccessRules accessRules() {
		return new AccessRules();
	}
}
