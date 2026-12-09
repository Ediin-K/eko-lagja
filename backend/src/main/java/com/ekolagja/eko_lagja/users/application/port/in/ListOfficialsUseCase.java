package com.ekolagja.eko_lagja.users.application.port.in;

import java.util.List;

public interface ListOfficialsUseCase {

	List<UserView> listOfficials();

	List<DepartmentView> listDepartments();
}
