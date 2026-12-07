package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.util.List;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

public interface ManageComplaintCategoriesUseCase {

	Long createCategory(String name, String description, Long departmentId);

	void updateCategory(Long categoryId, String name, String description, Long departmentId);

	List<ComplaintCategory> listCategories();

	List<Department> listDepartments();

	record Department(Long id, String name) {
	}
}
