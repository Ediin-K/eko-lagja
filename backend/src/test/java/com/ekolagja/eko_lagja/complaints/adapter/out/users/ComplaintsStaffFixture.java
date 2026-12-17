package com.ekolagja.eko_lagja.complaints.adapter.out.users;

import org.springframework.jdbc.core.JdbcTemplate;

public final class ComplaintsStaffFixture {

	private ComplaintsStaffFixture() {
	}

	public static void insert(JdbcTemplate jdbc) {
		for (long id = 1; id <= 5; id++) {
			jdbc.update("insert into neighbourhoods (id, name) values (?, ?)", id, "Neighbourhood " + id);
		}
		jdbc.update("insert into departments (id, name) values (1, 'Sektori i rrugëve')");
		jdbc.update("insert into departments (id, name) values (2, 'Sektori i ndriçimit publik')");
		jdbc.update("insert into departments (id, name) values (3, 'Sektori i mbeturinave')");
		official(jdbc, 11, "Besnik Shala", 1);
		official(jdbc, 12, "Lirie Bytyqi", 1);
		official(jdbc, 13, "Gëzim Rexhepi", 1);
		official(jdbc, 21, "Mimoza Kelmendi", 2);
		official(jdbc, 22, "Fatos Hasani", 2);
		official(jdbc, 23, "Shpresa Ahmeti", 2);
		official(jdbc, 31, "Agron Dervishi", 3);
		official(jdbc, 32, "Valbona Mustafa", 3);
		official(jdbc, 33, "Ilir Sopi", 3);
		covers(jdbc, 12, 1);
		covers(jdbc, 13, 2);
		covers(jdbc, 13, 3);
		covers(jdbc, 22, 1);
		covers(jdbc, 23, 2);
		covers(jdbc, 23, 3);
		covers(jdbc, 32, 1);
		covers(jdbc, 33, 2);
		covers(jdbc, 33, 3);
	}

	private static void official(JdbcTemplate jdbc, long id, String name, long departmentId) {
		jdbc.update("insert into users (id, full_name, email, role, department_id) values (?, ?, ?, 'OFFICIAL', ?)",
				id, name, "official" + id + "@ekolagja.test", departmentId);
	}

	private static void covers(JdbcTemplate jdbc, long officialId, long neighbourhoodId) {
		jdbc.update("insert into official_neighbourhoods (official_id, neighbourhood_id) values (?, ?)",
				officialId, neighbourhoodId);
	}
}
