package com.ekolagja.eko_lagja.polls.application.port.out;

public interface CurrentUser {

    String getCurrentResidentId();

    boolean isAuthenticated();

    boolean isOfficial();

}
