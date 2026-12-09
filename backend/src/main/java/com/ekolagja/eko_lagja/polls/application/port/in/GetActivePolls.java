
package com.ekolagja.eko_lagja.polls.application.port.in;

import java.util.List;

import com.ekolagja.eko_lagja.polls.domain.Poll;

public interface GetActivePolls {

    List<Poll> getActivePolls();
}
