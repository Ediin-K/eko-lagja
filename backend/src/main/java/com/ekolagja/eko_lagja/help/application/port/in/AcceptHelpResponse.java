package com.ekolagja.eko_lagja.help.application.port.in;

import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface AcceptHelpResponse {

    HelpPost accept(
            Long helpPostId,
            Long responseId,
            Long authorId
    );
}
