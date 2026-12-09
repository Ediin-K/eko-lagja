
package com.ekolagja.eko_lagja.polls.adapter.out.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.polls.application.port.out.EventPublisher;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

@Component
public class SpringEventPublisherAdapter implements EventPublisher {

    private final ApplicationEventPublisher eventPublisher;

    public SpringEventPublisherAdapter(
            ApplicationEventPublisher eventPublisher
    ) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void publish(PollOpened event) {
        eventPublisher.publishEvent(event);
    }

    @Override
    public void publish(PollClosed event) {
        eventPublisher.publishEvent(event);
    }
}
