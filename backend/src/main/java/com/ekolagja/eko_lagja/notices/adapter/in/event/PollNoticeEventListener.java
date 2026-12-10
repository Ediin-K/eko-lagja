
package com.ekolagja.eko_lagja.notices.adapter.in.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.dto.NoticeRequest;
import com.ekolagja.eko_lagja.notices.application.port.in.NoticeApi;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

@Component
public class PollNoticeEventListener {

    private final NoticeApi noticeApi;

    public PollNoticeEventListener(NoticeApi noticeApi) {
        this.noticeApi = noticeApi;
    }

    @EventListener
    public void handlePollOpened(PollOpened event) {
        NoticeRequest request = new NoticeRequest(
                "Sondazh i ri",
                "Është hapur sondazhi: " + event.question()
        );

        noticeApi.create(request);
    }

    @EventListener
    public void handlePollClosed(PollClosed event) {
        NoticeRequest request = new NoticeRequest(
                "Sondazhi u mbyll",
                "Sondazhi është mbyllur: " + event.question()
        );

        noticeApi.create(request);
    }
}
