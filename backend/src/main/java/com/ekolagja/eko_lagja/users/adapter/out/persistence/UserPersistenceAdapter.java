package com.ekolagja.eko_lagja.users.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.users.application.port.in.EmailTakenException;
import com.ekolagja.eko_lagja.users.application.port.in.NeighbourhoodView;
import com.ekolagja.eko_lagja.users.application.port.out.NeighbourhoodCatalog;
import com.ekolagja.eko_lagja.users.application.port.out.Neighbourhoods;
import com.ekolagja.eko_lagja.users.application.port.out.Officials;
import com.ekolagja.eko_lagja.users.application.port.out.Residents;
import com.ekolagja.eko_lagja.users.application.port.out.Users;
import com.ekolagja.eko_lagja.users.domain.User;
import com.ekolagja.eko_lagja.users.domain.UserRole;

@Component("usersPersistenceAdapter")
class UserPersistenceAdapter implements Users, Residents, Neighbourhoods, NeighbourhoodCatalog, Officials {

	private final UserJpaRepository users;
	private final NeighbourhoodJpaRepository neighbourhoods;

	UserPersistenceAdapter(UserJpaRepository users, NeighbourhoodJpaRepository neighbourhoods) {
		this.users = users;
		this.neighbourhoods = neighbourhoods;
	}

	@Override
	public Optional<User> findByEmail(String email) {
		return users.findByEmail(email).map(UserJpaEntity::toDomain);
	}

	@Override
	public Optional<User> findById(Long id) {
		return id == null ? Optional.empty() : users.findById(id).map(UserJpaEntity::toDomain);
	}

	@Override
	public User save(User user) {
		try {
			return users.saveAndFlush(UserJpaEntity.from(user)).toDomain();
		} catch (DataIntegrityViolationException e) {
			throw new EmailTakenException();
		}
	}

	@Override
	public List<User> findByRole(UserRole role) {
		return users.findByRoleOrderByFullNameAscIdAsc(role).stream().map(UserJpaEntity::toDomain).toList();
	}

	@Override
	public Set<Long> allIds() {
		return users.findIdsByRole(UserRole.RESIDENT);
	}

	@Override
	public Set<Long> idsIn(Set<Long> neighbourhoodIds) {
		return neighbourhoodIds.isEmpty() ? Set.of() : users.findIdsByRoleIn(UserRole.RESIDENT, neighbourhoodIds);
	}

	@Override
	public Set<Long> idsFor(Long departmentId, Long neighbourhoodId) {
		if (departmentId == null || neighbourhoodId == null) {
			return Set.of();
		}
		return new java.util.TreeSet<>(users.findOfficialIdsFor(departmentId, neighbourhoodId));
	}

	@Override
	public boolean exists(Long neighbourhoodId) {
		return neighbourhoodId != null && neighbourhoods.existsById(neighbourhoodId);
	}

	@Override
	public List<NeighbourhoodView> all() {
		return neighbourhoods.findAll().stream().map(NeighbourhoodJpaEntity::toView)
				.sorted(java.util.Comparator.comparing(NeighbourhoodView::name)).toList();
	}
}
