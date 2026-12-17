package com.ekolagja.eko_lagja.users;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UsersApi {

	Optional<String> fullNameOf(Long userId);

	boolean isResident(Long userId);

	Optional<Long> neighbourhoodOf(Long residentId);

	Set<Long> residentIds();

	Set<Long> residentIdsIn(Set<Long> neighbourhoodIds);

	boolean neighbourhoodsExist(Set<Long> neighbourhoodIds);

	boolean departmentExists(Long departmentId);

	List<Long> departmentIds();

	Optional<String> departmentNameOf(Long departmentId);

	Set<Long> officialIdsFor(Long departmentId, Long neighbourhoodId);
}
