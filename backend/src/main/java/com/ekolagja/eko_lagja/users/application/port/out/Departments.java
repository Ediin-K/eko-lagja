package com.ekolagja.eko_lagja.users.application.port.out;

import java.util.List;
import java.util.Optional;

import com.ekolagja.eko_lagja.users.application.port.in.DepartmentView;

public interface Departments {

	boolean exists(Long departmentId);

	List<DepartmentView> all();

	Optional<String> nameOf(Long departmentId);
}
