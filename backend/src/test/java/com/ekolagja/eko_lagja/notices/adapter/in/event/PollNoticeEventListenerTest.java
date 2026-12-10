package com.ekolagja.eko_lagja.notices.adapter.in.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.dto.NoticeRequest;
import com.ekolagja.eko_lagja.model.Notice;
import com.ekolagja.eko_lagja.notices.application.port.in.NoticeApi;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

class PollNoticeEventListenerTest {

    @Test
    void pollOpenedMustCreateNotice() {
        FakeNoticeApi fakeApi = new FakeNoticeApi();
        PollNoticeEventListener listener = new PollNoticeEventListener(fakeApi);

        listener.handlePollOpened(
                new PollOpened(UUID.randomUUID(), "Pyetja testuese", LocalDateTime.now())
        );

        assertNotNull(fakeApi.createdRequest);
        assertEquals("Sondazh i ri", fakeApi.createdRequest.title());
        assertEquals("Është hapur sondazhi: Pyetja testuese",
                fakeApi.createdRequest.content());
    }

    @Test
    void pollClosedMustCreateNotice() {
        FakeNoticeApi fakeApi = new FakeNoticeApi();
        PollNoticeEventListener listener = new PollNoticeEventListener(fakeApi);

        listener.handlePollClosed(
                new PollClosed(UUID.randomUUID(), "Pyetja testuese", LocalDateTime.now())
        );

        assertNotNull(fakeApi.createdRequest);
        assertEquals("Sondazhi u mbyll", fakeApi.createdRequest.title());
        assertEquals("Sondazhi është mbyllur: Pyetja testuese",
                fakeApi.createdRequest.content());
    }

    private static class FakeNoticeApi implements NoticeApi {
        private NoticeRequest createdRequest;

        @Override
        public List<Notice> findAll() {
            return List.of();
        }

        @Override
        public Notice findById(Long id) {
            return null;
        }

        @Override
        public Notice create(NoticeRequest request) {
            this.createdRequest = request;
            return null;
        }

        @Override
        public void delete(Long id) {
        }
    }
}
