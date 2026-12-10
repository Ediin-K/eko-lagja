package com.ekolagja.eko_lagja.help.application.port.out;

import java.time.Instant;

public interface TimeProvider {

    Instant now();
}