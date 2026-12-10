package com.ekolagja.eko_lagja.help.application.port.in;

import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface CloseHelpPost {

    HelpPost close(
            Long helpPostId,
            Long authorId
    );
}