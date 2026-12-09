package com.ekolagja.eko_lagja.shared.application.port.in;

public interface SharedPartApi {

    boolean residentExists(String residentId);

    String getCurrentResidentId();

}
