
package com.ekolagja.eko_lagja.polls.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.shared.application.port.in.SharedPartApi;

@Component
public class CurrentUserAdapter implements CurrentUser {

    private final SharedPartApi sharedPartApi;

    public CurrentUserAdapter(SharedPartApi sharedPartApi) {
        this.sharedPartApi = sharedPartApi;
    }

    @Override
    public String getCurrentResidentId() {
        return sharedPartApi.getCurrentResidentId();
    }
}
