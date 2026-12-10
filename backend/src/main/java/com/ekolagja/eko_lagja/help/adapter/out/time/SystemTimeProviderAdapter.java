package com.ekolagja.eko_lagja.help.adapter.out.time;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.help.application.port.out.TimeProvider;

@Component
public class SystemTimeProviderAdapter implements TimeProvider {

    @Override
    public Instant now() {
        return Instant.now();
    }
}