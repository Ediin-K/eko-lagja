package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public interface Complaints {

	Complaint save(Complaint complaint);

	Optional<Complaint> findById(Long id);

	List<Complaint> findByResident(Long residentId, ComplaintStatus status, int page, int size);

	List<Complaint> findByCategories(Collection<Long> categoryIds, ComplaintStatus status, int page, int size);

	Map<ComplaintStatus, Long> countByResident(Long residentId);

	Map<ComplaintStatus, Long> countByCategories(Collection<Long> categoryIds);

	boolean hasOpenInCategory(Long categoryId);
}
