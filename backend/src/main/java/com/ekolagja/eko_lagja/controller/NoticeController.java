
package com.ekolagja.eko_lagja.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.dto.NoticeRequest;
import com.ekolagja.eko_lagja.model.Notice;
import com.ekolagja.eko_lagja.notices.application.port.in.NoticeApi;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeApi noticeApi;

    public NoticeController(NoticeApi noticeApi) {
        this.noticeApi = noticeApi;
    }

    @GetMapping
    public List<Notice> list() {
        return noticeApi.findAll();
    }

    @GetMapping("/{id}")
    public Notice get(@PathVariable Long id) {
        return noticeApi.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Notice create(@Valid @RequestBody NoticeRequest request) {
        return noticeApi.create(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        noticeApi.delete(id);
    }
}
