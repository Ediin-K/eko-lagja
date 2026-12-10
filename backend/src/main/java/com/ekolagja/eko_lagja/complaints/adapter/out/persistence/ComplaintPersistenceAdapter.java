package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintPersistencePort;
import com.ekolagja.eko_lagja.model.Complaint;
import com.ekolagja.eko_lagja.repository.ComplaintRepository;

@Component
public class ComplaintPersistenceAdapter implements ComplaintPersistencePort {

    private final ComplaintRepository complaintRepository;

    public ComplaintPersistenceAdapter(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    @Override
    public List<Complaint> findAll() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Optional<Complaint> findById(Long id) {
        return complaintRepository.findById(id);
    }

    @Override
    public Complaint save(Complaint complaint) {
        return complaintRepository.save(complaint);
    }
}