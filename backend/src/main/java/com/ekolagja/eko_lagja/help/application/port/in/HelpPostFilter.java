package com.ekolagja.eko_lagja.help.application.port.in;

import com.ekolagja.eko_lagja.help.domain.HelpPostStatus;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;

public record HelpPostFilter(HelpPostType type, HelpPostStatus status, int page, int size) {

	public static final int MAX_PAGE_SIZE = 50;

	public HelpPostFilter {
		if (page < 0 || (long) page * size > Integer.MAX_VALUE) {
			throw new IllegalArgumentException("Invalid page");
		}
		if (size < 1 || size > MAX_PAGE_SIZE) {
			throw new IllegalArgumentException("Invalid size");
		}
		if (status == null) {
			status = HelpPostStatus.OPEN;
		}
	}
}
