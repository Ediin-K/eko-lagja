package com.ekolagja.eko_lagja.users;

import java.util.Optional;
import java.util.Set;

public interface UsersApi {

	Optional<String> fullNameOf(Long userId);

	boolean isResident(Long userId);

	Set<Long> residentIds();

	Set<Long> residentIdsIn(Set<Long> neighbourhoodIds);

	boolean neighbourhoodsExist(Set<Long> neighbourhoodIds);
}
