package com.ekolagja.eko_lagja.help.application.port.in;

import java.util.Optional;

import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface GetHelpPost {

    Optional<HelpPost> getById(Long helpPostId);
}