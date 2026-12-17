package com.ekolagja.eko_lagja.notices;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ekolagja.eko_lagja.notices.application.port.out.CurrentUser;
import com.ekolagja.eko_lagja.notices.application.port.out.Notifications;
import com.ekolagja.eko_lagja.notices.application.service.NotificationService;

@Configuration
class NotificationConfiguration {

	@Bean
	NotificationService notificationService(Notifications notifications, CurrentUser currentUser) {
		return new NotificationService(notifications, currentUser, Clock.systemUTC());
	}
}
