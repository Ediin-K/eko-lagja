
package com.ekolagja.eko_lagja.polls.application.port.in.dto;

import java.util.List;
import java.util.UUID;

public record PollResults(
        UUID pollId,
        String question,
        int totalVotes,
        List<OptionResult> options
) {

    public record OptionResult(
            UUID optionId,
            String text,
            int votes,
            double percentage
    ) {
    }
}
