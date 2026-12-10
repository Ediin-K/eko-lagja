package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ekolagja.eko_lagja.help.adapter.out.persistence.entity.HelpPostEntity;

public interface HelpPostRepository extends JpaRepository<HelpPostEntity, Long> {
}