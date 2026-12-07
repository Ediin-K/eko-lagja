package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.DepartmentDirectory;

@Component("complaintsStubDepartmentDirectory")
class StubDepartmentDirectory implements DepartmentDirectory {

	private static final Map<Long, String> DEPARTMENTS = Map.of(
			1L, "Sektori i rrugëve",
			2L, "Sektori i ndriçimit publik",
			3L, "Sektori i mbeturinave");

	@Override
	public boolean exists(Long departmentId) {
		return departmentId != null && DEPARTMENTS.containsKey(departmentId);
	}

	@Override
	public List<Long> ids() {
		return DEPARTMENTS.keySet().stream().sorted().toList();
	}

	@Override
	public String nameOf(Long departmentId) {
		return departmentId == null ? null : DEPARTMENTS.get(departmentId);
	}
}
