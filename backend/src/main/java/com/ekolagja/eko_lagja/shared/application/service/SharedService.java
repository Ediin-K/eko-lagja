
package com.ekolagja.eko_lagja.shared.application.service;

import org.springframework.stereotype.Service;

import com.ekolagja.eko_lagja.shared.application.port.in.SharedPartApi;
import com.ekolagja.eko_lagja.shared.application.port.out.ResidentRepository;

@Service
public class SharedService implements SharedPartApi {

    private final ResidentRepository residentRepository;

    public SharedService(ResidentRepository residentRepository) {
        this.residentRepository = residentRepository;
    }

    @Override
    public boolean residentExists(String residentId) {
        return residentRepository.existsById(residentId);
    }

    @Override
    public String getCurrentResidentId() {
        return "resident-1";
    }
}
