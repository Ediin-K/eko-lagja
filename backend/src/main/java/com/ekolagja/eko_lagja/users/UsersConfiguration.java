package com.ekolagja.eko_lagja.users;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ekolagja.eko_lagja.users.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.users.application.port.out.Departments;
import com.ekolagja.eko_lagja.users.application.port.out.NeighbourhoodCatalog;
import com.ekolagja.eko_lagja.users.application.port.out.Neighbourhoods;
import com.ekolagja.eko_lagja.users.application.port.out.PasswordHasher;
import com.ekolagja.eko_lagja.users.application.port.out.TokenIssuer;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.application.service.LoginThrottle;
import com.ekolagja.eko_lagja.users.application.service.NeighbourhoodService;
import com.ekolagja.eko_lagja.users.application.service.OfficialService;
import com.ekolagja.eko_lagja.users.application.service.UserService;

@Configuration
class UsersConfiguration {

	@Bean
	UserService userService(Users users, Neighbourhoods neighbourhoods, PasswordHasher hasher,
			TokenIssuer tokens) {
		return new UserService(users, neighbourhoods, hasher, tokens, new LoginThrottle(Clock.systemUTC()));
	}

	@Bean
	OfficialService officialService(Users users, Departments departments, PasswordHasher hasher,
			CurrentUser currentUser) {
		return new OfficialService(users, departments, hasher, currentUser);
	}

	@Bean
	NeighbourhoodService neighbourhoodService(NeighbourhoodCatalog catalog) {
		return new NeighbourhoodService(catalog);
	}
}
