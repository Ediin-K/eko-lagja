
package com.ekolagja.eko_lagja.notices.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.model.Notice;

public interface NoticePersistencePort {

    List<Notice> findAll();

    Optional<Notice> findById(Long id);

    Notice save(Notice notice);

    void delete(Notice notice);
}
