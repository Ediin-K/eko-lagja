package com.ekolagja.eko_lagja.help.application.port.in;

import com.ekolagja.eko_lagja.help.domain.HelpPostType;

public record PublishHelpPostCommand(HelpPostType type, String title, String description, String category) {
}
