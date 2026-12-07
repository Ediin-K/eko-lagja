package com.ekolagja.eko_lagja.complaints.adapter.in.web;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

record CategoryResponse(Long id, String name, String description, Long departmentId) {

	static CategoryResponse from(ComplaintCategory category) {
		return new CategoryResponse(category.id(), category.name(), category.description(), category.departmentId());
	}
}
