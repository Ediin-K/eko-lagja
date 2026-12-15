package com.ekolagja.eko_lagja.polls.adapter.out.persistence.repository;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity.PollEntity;

public interface PollRepository extends JpaRepository<PollEntity, UUID> {
    List<PollEntity> findAllByOrderByStartDateDesc();
}
