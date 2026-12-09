package com.ekolagja.eko_lagja.polls.application.port.out;

import com.ekolagja.eko_lagja.shared.events.PollOpened;
import com.ekolagja.eko_lagja.shared.events.PollClosed;

public interface EventPublisher {

    void publish(PollOpened event);

    void publish(PollClosed event);
}