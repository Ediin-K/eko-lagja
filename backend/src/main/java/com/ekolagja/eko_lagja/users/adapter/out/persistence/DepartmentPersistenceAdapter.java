package com.ekolagja.eko_lagja.users.adapter.out.persistence;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.users.application.port.in.DepartmentView;
import com.ekolagja.eko_lagja.users.application.port.out.Departments;

@Component("usersDepartmentPersistenceAdapter")
class DepartmentPersistenceAdapter implements Departments {

	private final DepartmentJpaRepository departments;

	DepartmentPersistenceAdapter(DepartmentJpaRepository departments) {
		this.departments = departments;
	}

	@Override
	public boolean exists(Long departmentId) {
		return departmentId != null && departments.existsById(departmentId);
	}

	@Override
	public List<DepartmentView> all() {
		return departments.findAll().stream().map(DepartmentJpaEntity::toView)
				.sorted(Comparator.comparing(DepartmentView::name)).toList();
	}
}
