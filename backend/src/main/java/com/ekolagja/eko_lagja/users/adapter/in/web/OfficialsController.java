package com.ekolagja.eko_lagja.users.adapter.in.web;

import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ekolagja.eko_lagja.users.application.port.in.CreateOfficialCommand;
import com.ekolagja.eko_lagja.users.application.port.in.CreateOfficialUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.DepartmentView;
import com.ekolagja.eko_lagja.users.application.port.in.ListOfficialsUseCase;
import com.ekolagja.eko_lagja.users.application.port.in.UserView;

@RestController
@RequestMapping("/api/admin")
class OfficialsController {

	private final CreateOfficialUseCase create;
	private final ListOfficialsUseCase list;

	OfficialsController(CreateOfficialUseCase create, ListOfficialsUseCase list) {
		this.create = create;
		this.list = list;
	}

	@PostMapping("/officials")
	ResponseEntity<UserView> create(@RequestBody CreateOfficialRequest request) {
		UserView created = create.createOfficial(new CreateOfficialCommand(request.fullName(), request.email(),
				request.password(), request.departmentId()));
		return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(created);
	}

	@GetMapping("/officials")
	ResponseEntity<List<UserView>> officials() {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(list.listOfficials());
	}

	@GetMapping("/departments")
	ResponseEntity<List<DepartmentView>> departments() {
		return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(list.listDepartments());
	}
}
