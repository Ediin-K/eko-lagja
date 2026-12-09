
package com.ekolagja.eko_lagja.shared.adapter.out;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.shared.application.port.out.ResidentRepository;

@Component
public class ResidentRepositoryAdapter implements ResidentRepository {

    @Override
    public boolean existsById(String residentId) {
        return "resident-1".equals(residentId);
    }
}
