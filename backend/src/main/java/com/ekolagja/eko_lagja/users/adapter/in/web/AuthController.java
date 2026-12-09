package com.ekolagja.eko_lagja.users.adapter.in.web;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.shared.security.AuthenticatedUser;
import com.ekolagja.eko_lagja.users.application.port.in.AuthSession;
import com.ekolagja.eko_lagja.users.application.port.in.GetProfileUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.LoginCommand;
import com.ekolagja.eko_lagja.users.application.port.in.LoginUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.RegisterCommand;
import com.ekolagja.eko_lagja.users.application.port.in.RegisterResidentUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.UserView;

@RestController
@RequestMapping("/api/auth")
class AuthController {

	private final RegisterResidentUseCase register;
	private final LoginUseCase login;
	private final GetProfileUseCase profile;

	AuthController(RegisterResidentUseCase register, LoginUseCase login, GetProfileUseCase profile) {
		this.register = register;
		this.login = login;
		this.profile = profile;
	}

	@PostMapping("/register")
	ResponseEntity<AuthSession> register(@RequestBody RegisterRequest request) {
		AuthSession session = register.register(new RegisterCommand(request.fullName(), request.email(),
				request.password(), request.neighbourhoodId()));
		return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(session);
	}

	@PostMapping("/login")
	ResponseEntity<AuthSession> login(@RequestBody LoginRequest request) {
		AuthSession session = login.login(new LoginCommand(request.email(), request.password()));
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(session);
	}

	@GetMapping("/me")
	ResponseEntity<UserView> me() {
		Long id = AuthenticatedUser.current().map(AuthenticatedUser::id).orElse(null);
		if (id == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(profile.profile(id));
	}
}
