package com.ekolagja.eko_lagja.help;

import java.time.Clock;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ekolagja.eko_lagja.help.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.help.application.port.out.HelpPosts;
import com.ekolagja.eko_lagja.help.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.help.application.service.HelpPostService;

@Configuration
class HelpConfiguration {

	@Bean
	HelpPostService helpPostService(HelpPosts helpPosts, CurrentUser currentUser, ResidentDirectory residents,
			ApplicationEventPublisher events) {
		return new HelpPostService(helpPosts, currentUser, residents, events, Clock.systemUTC());
	}
}
