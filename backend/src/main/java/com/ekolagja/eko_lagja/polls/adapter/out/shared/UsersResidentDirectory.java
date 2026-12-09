package com.ekolagja.eko_lagja.polls.adapter.out.shared;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.users.UsersApi;

@Component("pollsUsersResidentDirectory")
public class UsersResidentDirectory implements ResidentDirectory {

    private final UsersApi users;

    public UsersResidentDirectory(UsersApi users) {
        this.users = users;
    }

    @Override
    public boolean residentExists(String residentId) {
        try {
            return residentId != null && users.isResident(Long.parseLong(residentId));
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
