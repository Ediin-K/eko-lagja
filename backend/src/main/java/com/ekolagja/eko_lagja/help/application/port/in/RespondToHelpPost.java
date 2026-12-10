package com.ekolagja.eko_lagja.help.application.port.in;

import com.ekolagja.eko_lagja.help.domain.HelpResponse;

public interface RespondToHelpPost {

    HelpResponse respond(
            Long helpPostId,
            Long residentId,
            String message
    );
}
