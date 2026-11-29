package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.Optional;

import com.ekolagja.eko_lagja.complaints.domain.Complaint;

public interface Complaints {

	Complaint save(Complaint complaint);

	Optional<Complaint> findById(Long id);
}
