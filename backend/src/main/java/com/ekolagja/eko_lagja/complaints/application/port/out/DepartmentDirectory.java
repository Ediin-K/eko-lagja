package com.ekolagja.eko_lagja.complaints.application.port.out;

import java.util.List;

public interface DepartmentDirectory {

	boolean exists(Long departmentId);

	List<Long> ids();

	String nameOf(Long departmentId);
}
