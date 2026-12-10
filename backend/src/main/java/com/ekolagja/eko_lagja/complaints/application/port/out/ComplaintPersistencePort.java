package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.model.Complaint;

public interface ComplaintPersistencePort {

    List<Complaint> findAll();

    Optional<Complaint> findById(Long id);

    Complaint save(Complaint complaint);
}