
package com.ekolagja.eko_lagja.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ekolagja.eko_lagja.dto.NoticeRequest;
import com.ekolagja.eko_lagja.exception.NotFoundException;
import com.ekolagja.eko_lagja.model.Notice;
import com.ekolagja.eko_lagja.notices.application.port.in.NoticeApi;
import com.ekolagja.eko_lagja.notices.application.port.out.NoticePersistencePort;

@Service
public class NoticeService implements NoticeApi {

    private final NoticePersistencePort repository;

    public NoticeService(NoticePersistencePort repository) {
        this.repository = repository;
    }

    @Override
    public List<Notice> findAll() {
        return repository.findAll();
    }

    @Override
    public Notice findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notice " + id + " not found"));
    }

    @Override
    public Notice create(NoticeRequest request) {
        Notice notice = new Notice();
        notice.setTitle(request.title());
        notice.setContent(request.content());
        return repository.save(notice);
    }

    @Override
    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
