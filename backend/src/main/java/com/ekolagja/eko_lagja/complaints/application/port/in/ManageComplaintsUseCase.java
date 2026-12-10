package com.ekolagja.eko_lagja.complaints.application.port.in;

import java.util.List;

import com.ekolagja.eko_lagja.dto.ComplaintRequest;
import com.ekolagja.eko_lagja.model.Complaint;
import com.ekolagja.eko_lagja.model.ComplaintStatus;

public interface ManageComplaintsUseCase {

    List<Complaint> findAll();

    Complaint findById(Long id);

    Complaint create(ComplaintRequest request);

    Complaint updateStatus(Long id, ComplaintStatus status);
}