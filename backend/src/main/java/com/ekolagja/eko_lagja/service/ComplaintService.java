
package com.ekolagja.eko_lagja.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ekolagja.eko_lagja.complaints.application.port.in.ManageComplaintsUseCase;
import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintPersistencePort;
import com.ekolagja.eko_lagja.dto.ComplaintRequest;
import com.ekolagja.eko_lagja.exception.NotFoundException;
import com.ekolagja.eko_lagja.model.Complaint;
import com.ekolagja.eko_lagja.model.ComplaintStatus;

@Service
public class ComplaintService implements ManageComplaintsUseCase {

    private final ComplaintPersistencePort repository;

    public ComplaintService(ComplaintPersistencePort repository) {
        this.repository = repository;
    }

    @Override
    public List<Complaint> findAll() {
        return repository.findAll();
    }

    @Override
    public Complaint findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Complaint " + id + " not found"));
    }

    @Override
    public Complaint create(ComplaintRequest request) {
        Complaint complaint = new Complaint();
        complaint.setTitle(request.title());
        complaint.setDescription(request.description());
        complaint.setLocation(request.location());
        return repository.save(complaint);
    }

    @Override
    public Complaint updateStatus(Long id, ComplaintStatus status) {
        Complaint complaint = findById(id);
        complaint.setStatus(status);
        return repository.save(complaint);
    }
}
