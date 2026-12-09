package com.ekolagja.eko_lagja.users.application.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

public class LoginThrottle {

	static final int MAX_FAILURES = 5;
	static final Duration LOCK = Duration.ofMinutes(1);

	private record Attempts(int failures, Instant lockedUntil) {
	}

	private final ConcurrentHashMap<String, Attempts> attempts = new ConcurrentHashMap<>();
	private final Clock clock;

	public LoginThrottle(Clock clock) {
		this.clock = clock;
	}

	public boolean isLocked(String key) {
		Attempts current = attempts.get(key);
		return current != null && current.lockedUntil() != null && clock.instant().isBefore(current.lockedUntil());
	}

	public void failed(String key) {
		Instant now = clock.instant();
		attempts.compute(key, (k, current) -> {
			int failures = current == null || isExpired(current, now) ? 1 : current.failures() + 1;
			return failures >= MAX_FAILURES ? new Attempts(0, now.plus(LOCK)) : new Attempts(failures, null);
		});
	}

	public void succeeded(String key) {
		attempts.remove(key);
	}

	private static boolean isExpired(Attempts attempts, Instant now) {
		return attempts.lockedUntil() != null && !now.isBefore(attempts.lockedUntil());
	}
}
