package com.ekolagja.eko_lagja.help.application.port.in;

import java.util.List;

public interface ListHelpPostsUseCase {

	List<HelpPostSummary> list(HelpPostFilter filter);
}
