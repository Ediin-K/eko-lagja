package com.ekolagja.eko_lagja.users.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ekolagja.eko_lagja.users.domain.UserRole;

interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {

	Optional<UserJpaEntity> findByEmail(String email);

	List<UserJpaEntity> findByRoleOrderByFullNameAscIdAsc(UserRole role);

	@Query("select u.id from UserJpaEntity u where u.role = :role")
	Set<Long> findIdsByRole(@Param("role") UserRole role);

	@Query(value = "select u.id from users u where u.role = 'OFFICIAL' and u.department_id = :departmentId "
			+ "and (not exists (select 1 from official_neighbourhoods o where o.official_id = u.id) "
			+ "or exists (select 1 from official_neighbourhoods o where o.official_id = u.id "
			+ "and o.neighbourhood_id = :neighbourhoodId))", nativeQuery = true)
	List<Long> findOfficialIdsFor(@Param("departmentId") Long departmentId,
			@Param("neighbourhoodId") Long neighbourhoodId);

	@Query("select u.id from UserJpaEntity u where u.role = :role and u.neighbourhoodId in :neighbourhoodIds")
	Set<Long> findIdsByRoleIn(@Param("role") UserRole role,
			@Param("neighbourhoodIds") Set<Long> neighbourhoodIds);
}
