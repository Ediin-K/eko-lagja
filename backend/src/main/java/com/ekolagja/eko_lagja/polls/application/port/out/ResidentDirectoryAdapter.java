package com.ekolagja.eko_lagja.polls.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;

@Component
public class ResidentDirectoryAdapter implements ResidentDirectory {

    @Override
    public boolean residentExists(String residentId) {
        return "resident-1".equals(residentId);
    }
}