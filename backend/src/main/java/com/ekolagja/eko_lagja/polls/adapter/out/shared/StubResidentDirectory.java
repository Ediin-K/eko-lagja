package com.ekolagja.eko_lagja.polls.adapter.out.shared;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;

@Component("pollsStubResidentDirectory")
public class StubResidentDirectory implements ResidentDirectory {

    @Override
    public boolean residentExists(String residentId) {
        return "resident-1".equals(residentId);
    }
}