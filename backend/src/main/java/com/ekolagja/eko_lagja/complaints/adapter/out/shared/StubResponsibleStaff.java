package com.ekolagja.eko_lagja.complaints.adapter.out.shared;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.ekolagja.eko_lagja.complaints.application.port.out.ResponsibleStaff;

@Component("complaintsStubResponsibleStaff")
class StubResponsibleStaff implements ResponsibleStaff {

	private record SampleOfficial(Long id, String name, Long departmentId, Set<Long> neighbourhoodIds) {
	}

	private static final Set<Long> EVERYWHERE = Set.of();

	private static final List<SampleOfficial> OFFICIALS = List.of(
			new SampleOfficial(11L, "Besnik Shala", 1L, EVERYWHERE),
			new SampleOfficial(12L, "Lirie Bytyqi", 1L, Set.of(1L)),
			new SampleOfficial(13L, "Gëzim Rexhepi", 1L, Set.of(2L, 3L)),
			new SampleOfficial(21L, "Mimoza Kelmendi", 2L, EVERYWHERE),
			new SampleOfficial(22L, "Fatos Hasani", 2L, Set.of(1L)),
			new SampleOfficial(23L, "Shpresa Ahmeti", 2L, Set.of(2L, 3L)),
			new SampleOfficial(31L, "Agron Dervishi", 3L, EVERYWHERE),
			new SampleOfficial(32L, "Valbona Mustafa", 3L, Set.of(1L)),
			new SampleOfficial(33L, "Ilir Sopi", 3L, Set.of(2L, 3L)));

	@Override
	public boolean covers(Long officialId, Long departmentId, Long neighbourhoodId) {
		return OFFICIALS.stream().anyMatch(official -> official.id().equals(officialId)
				&& covers(official, departmentId, neighbourhoodId));
	}

	@Override
	public Set<Long> officialsFor(Long departmentId, Long neighbourhoodId) {
		return OFFICIALS.stream()
				.filter(official -> covers(official, departmentId, neighbourhoodId))
				.map(SampleOfficial::id)
				.collect(Collectors.toCollection(TreeSet::new));
	}

	@Override
	public String nameOf(Long officialId) {
		return OFFICIALS.stream()
				.filter(official -> official.id().equals(officialId))
				.map(SampleOfficial::name)
				.findFirst()
				.orElse(null);
	}

	private static boolean covers(SampleOfficial official, Long departmentId, Long neighbourhoodId) {
		return official.departmentId().equals(departmentId) && neighbourhoodId != null
				&& (official.neighbourhoodIds().isEmpty() || official.neighbourhoodIds().contains(neighbourhoodId));
	}
}
