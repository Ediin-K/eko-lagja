package com.ekolagja.eko_lagja.complaints.adapter.out.persistence;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ekolagja.eko_lagja.complaints.domain.ComplaintCategory;

@Component("complaintsSampleCategories")
@Profile("!prod")
class SampleCategories implements ApplicationRunner {

	private final ComplaintCategoryJpaRepository repository;

	SampleCategories(ComplaintCategoryJpaRepository repository) {
		this.repository = repository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (repository.count() > 0) {
			return;
		}
		List<ComplaintCategory> samples = List.of(
				ComplaintCategory.create("Rrugët dhe trotuaret",
						"Gropa, trotuare të dëmtuara ose rrugë të bllokuara.", 1L),
				ComplaintCategory.create("Ndriçimi publik",
						"Llamba rrugore që nuk ndizen ose ndizen gjatë ditës.", 2L),
				ComplaintCategory.create("Mbeturinat",
						"Kontejnerë të mbushur ose mbeturina të hedhura jashtë tyre.", 3L));
		samples.forEach(sample -> repository.save(ComplaintCategoryJpaEntity.from(sample)));
	}
}
