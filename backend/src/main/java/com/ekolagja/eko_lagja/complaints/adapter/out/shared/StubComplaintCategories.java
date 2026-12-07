package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ComplaintCategories;
import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

@Component("complaintsStubComplaintCategories")
class StubComplaintCategories implements ComplaintCategories {

	private static final Map<Long, ComplaintCategory> CATEGORIES = Map.of(
			1L, new ComplaintCategory(1L, "Rrugët dhe trotuaret",
					"Gropa, trotuare të dëmtuara ose rrugë të bllokuara.", 1L),
			2L, new ComplaintCategory(2L, "Ndriçimi publik",
					"Llamba rrugore që nuk ndizen ose ndizen gjatë ditës.", 2L),
			3L, new ComplaintCategory(3L, "Mbeturinat",
					"Kontejnerë të mbushur ose mbeturina të hedhura jashtë tyre.", 3L));

	@Override
	public Optional<ComplaintCategory> findById(Long id) {
		return Optional.ofNullable(id).map(CATEGORIES::get);
	}

	@Override
	public List<ComplaintCategory> findByDepartment(Long departmentId) {
		return CATEGORIES.values().stream()
				.filter(category -> category.departmentId().equals(departmentId))
				.sorted(Comparator.comparing(ComplaintCategory::id))
				.toList();
	}
}
