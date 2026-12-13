package com.ekolagja.eko_lagja.help.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface HelpPosts {

	HelpPost save(HelpPost post);

	Optional<HelpPost> findById(Long id);

	List<HelpPost> findIn(Long neighbourhoodId, HelpPostFilter filter);
}
