package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface ComplaintJpaRepository extends JpaRepository<ComplaintJpaEntity, Long> {
}
