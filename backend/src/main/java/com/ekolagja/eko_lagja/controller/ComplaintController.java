
package com.ekolagja.eko_lagja.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.complaints.application.port.in.ManageComplaintsUseCase;
import com.ekolagja.eko_lagja.dto.ComplaintRequest;
import com.ekolagja.eko_lagja.model.Complaint;
import com.ekolagja.eko_lagja.model.ComplaintStatus;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ManageComplaintsUseCase service;

    public ComplaintController(ManageComplaintsUseCase service) {
        this.service = service;
    }

    @GetMapping
    public List<Complaint> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public Complaint get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Complaint create(@Valid @RequestBody ComplaintRequest request) {
        return service.create(request);
    }

    @PatchMapping("/{id}/status")
    public Complaint updateStatus(@PathVariable Long id, @RequestParam ComplaintStatus status) {
        return service.updateStatus(id, status);
    }
}
