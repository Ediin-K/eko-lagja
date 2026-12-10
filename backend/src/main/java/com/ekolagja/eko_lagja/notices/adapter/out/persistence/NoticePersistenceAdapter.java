
package com.ekolagja.eko_lagja.notices.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.model.Notice;
import com.ekolagja.eko_lagja.notices.application.port.out.NoticePersistencePort;
import com.ekolagja.eko_lagja.repository.NoticeRepository;

@Component
public class NoticePersistenceAdapter implements NoticePersistencePort {

    private final NoticeRepository noticeRepository;

    public NoticePersistenceAdapter(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    @Override
    public List<Notice> findAll() {
        return noticeRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Optional<Notice> findById(Long id) {
        return noticeRepository.findById(id);
    }

    @Override
    public Notice save(Notice notice) {
        return noticeRepository.save(notice);
    }

   @Override
public void delete(Notice notice) {
    noticeRepository.delete(notice);
    }
}