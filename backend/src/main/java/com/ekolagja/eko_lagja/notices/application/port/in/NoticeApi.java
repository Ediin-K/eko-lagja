
package com.ekolagja.eko_lagja.notices.application.port.in;

import java.util.List;

import com.ekolagja.eko_lagja.dto.NoticeRequest;
import com.ekolagja.eko_lagja.model.Notice;

public interface NoticeApi {

    List<Notice> findAll();

    Notice findById(Long id);

    Notice create(NoticeRequest request);

    void delete(Long id);
}
