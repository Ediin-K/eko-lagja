package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

public interface ComplaintCategories {

	Optional<ComplaintCategory> findById(Long id);

	List<ComplaintCategory> findByDepartment(Long departmentId);
}
