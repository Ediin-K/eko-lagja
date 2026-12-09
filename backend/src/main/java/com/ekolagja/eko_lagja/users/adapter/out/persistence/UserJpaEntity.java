package com.ekolagja.eko_lagja.users.adapter.out.persistence;

import java.time.Instant;

import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
class UserJpaEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "full_name", nullable = false, length = User.NAME_MAX_LENGTH)
	private String fullName;

	@Column(name = "email", nullable = false, unique = true, length = User.EMAIL_MAX_LENGTH)
	private String email;

	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false, length = 20)
	private UserRole role;

	@Column(name = "neighbourhood_id")
	private Long neighbourhoodId;

	@Column(name = "department_id")
	private Long departmentId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "password_hash", length = 100)
	private String passwordHash;

	protected UserJpaEntity() {
	}

	static UserJpaEntity from(User user) {
		UserJpaEntity entity = new UserJpaEntity();
		entity.fullName = user.getFullName();
		entity.email = user.getEmail();
		entity.role = user.getRole();
		entity.neighbourhoodId = user.getNeighbourhoodId();
		entity.departmentId = user.getDepartmentId();
		entity.passwordHash = user.getPasswordHash();
		entity.createdAt = Instant.now();
		return entity;
	}

	User toDomain() {
		return User.restore(id, fullName, email, role, neighbourhoodId, departmentId, passwordHash);
	}
}
