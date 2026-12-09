
package com.ekolagja.eko_lagja.polls.adapter.out.persistence;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.shared.application.port.in.SharedPartApi;

@Component
public class ResidentDirectoryAdapter implements ResidentDirectory {

    private final SharedPartApi sharedPartApi;

    public ResidentDirectoryAdapter(SharedPartApi sharedPartApi) {
        this.sharedPartApi = sharedPartApi;
    }

    @Override
    public boolean residentExists(String residentId) {
        return sharedPartApi.residentExists(residentId);
    }
}
