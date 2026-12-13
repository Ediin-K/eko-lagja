package com.ekolagja.eko_lagja.users.application.port.out;

import java.util.Set;

public interface Residents {

	Set<Long> allIds();

	Set<Long> idsIn(Set<Long> neighbourhoodIds);
}
