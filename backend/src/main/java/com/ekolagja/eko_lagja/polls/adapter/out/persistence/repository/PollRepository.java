
package com.ekolagja.eko_lagja.polls.adapter.out.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ekolagja.eko_lagja.polls.adapter.out.persistence.entity.PollEntity;

public interface PollRepository extends JpaRepository<PollEntity, UUID> {

    List<PollEntity> findAllByStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String status,
            LocalDateTime nowForStart,
            LocalDateTime nowForEnd
    );
}
