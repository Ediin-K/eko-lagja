package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus;

public interface Complaints {

	Complaint save(Complaint complaint);

	Optional<Complaint> findById(Long id);

	List<Complaint> findByResident(Long residentId, ComplaintStatus status);

	List<Complaint> findByCategories(Collection<Long> categoryIds, ComplaintStatus status);
}
