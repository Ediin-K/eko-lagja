package com.ekolagja.eko_lagja.help.adapter.out.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;

class StubCurrentUserProfileTest {

	private final ApplicationContextRunner context = new ApplicationContextRunner()
			.withUserConfiguration(StubCurrentUser.class, StubAnonymousCurrentUser.class);

	@Test
	void trustsDevelopmentHeadersOnlyInTheDevelopmentProfile() {
		context.withPropertyValues("spring.profiles.active=dev")
				.run(app -> assertThat(app.getBean(CurrentUser.class)).isInstanceOf(StubCurrentUser.class));
	}

	@Test
	void neverTrustsTheStubInProductionEvenIfDevelopmentIsAlsoActive() {
		context.withPropertyValues("spring.profiles.active=dev,prod")
				.run(app -> {
					CurrentUser user = app.getBean(CurrentUser.class);
					assertThat(user).isInstanceOf(StubAnonymousCurrentUser.class);
					assertThat(user.id()).isEmpty();
				});
	}

	@Test
	void hasNoAuthenticatedIdentityByDefault() {
		context.run(app -> assertThat(app.getBean(CurrentUser.class).id()).isEmpty());
	}
}
