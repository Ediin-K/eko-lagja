package com.ekolagja.eko_lagja.users.application.port.out;

import java.util.Set;

public interface Officials {

	Set<Long> idsFor(Long departmentId, Long neighbourhoodId);
}
