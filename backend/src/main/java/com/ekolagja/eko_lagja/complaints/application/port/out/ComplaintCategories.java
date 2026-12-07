package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

public interface ComplaintCategories {

	ComplaintCategory save(ComplaintCategory category);

	Optional<ComplaintCategory> findById(Long id);

	List<ComplaintCategory> findAll();

	List<ComplaintCategory> findByDepartment(Long departmentId);
}
