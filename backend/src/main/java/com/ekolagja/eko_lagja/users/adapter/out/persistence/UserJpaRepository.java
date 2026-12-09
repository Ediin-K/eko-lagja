package com.ekolagja.eko_lagja.users.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ekolagja.eko_lagja.users.domain.UserRole;

interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

	Optional<UserJpaEntity> findByEmail(String email);

	List<UserJpaEntity> findByRoleOrderByFullNameAscIdAsc(UserRole role);
}
