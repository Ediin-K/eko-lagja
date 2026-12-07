package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.Set;

public interface ResponsibleStaff {

	boolean covers(Long officialId, Long departmentId, Long neighbourhoodId);

	Set<Long> officialsFor(Long departmentId, Long neighbourhoodId);

	String nameOf(Long officialId);
}
