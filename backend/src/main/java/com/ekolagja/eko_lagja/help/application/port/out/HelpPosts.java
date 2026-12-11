package com.ekolagja.eko_lagja.help.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.help.application.port.in.HelpPostFilter;
import com.ekolagja.eko_lagja.help.domain.HelpPost;

public interface HelpPosts {

	// Returns the saved aggregate with generated ids assigned to the post and its responses.
	HelpPost save(HelpPost post);

	Optional<HelpPost> findById(Long id);

	// Applies the filter and pagination within the neighbourhood, newest first with id as a tie-breaker.
	List<HelpPost> findIn(Long neighbourhoodId, HelpPostFilter filter);
}
