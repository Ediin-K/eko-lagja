package com.ekolagja.eko_lagja.users.application.port.out;

import com.ekolagja.eko_lagja.users.domain.User;

public interface TokenIssuer {

	String issue(User user);
}
