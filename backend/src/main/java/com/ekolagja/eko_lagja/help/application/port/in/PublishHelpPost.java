package com.ekolagja.eko_lagja.help.application.port.in;

import com.ekolagja.eko_lagja.help.domain.HelpPost;
import com.ekolagja.eko_lagja.help.domain.HelpPostType;

public interface PublishHelpPost {
    HelpPost publish(
            Long authorId,
            Long neighbourhoodId,
            HelpPostType type,
            String title,
            String description,
            String category
    );
}
