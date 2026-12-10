package com.ekolagja.eko_lagja.help.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface HelpPostPersistencePort {

    HelpPost save(HelpPost helpPost);

    Optional<HelpPost> findById(Long id);

    List<HelpPost> findAll();
}