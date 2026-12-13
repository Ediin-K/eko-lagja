package com.ekolagja.eko_lagja.help.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.DriverManager;
import java.sql.SQLIntegrityConstraintViolationException;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

class HelpMigrationTest {

	@Test
	void migrationCreatesTheTablesAndProtectsResponseOwnershipAndUniqueness() throws Exception {
		try (var database = DriverManager.getConnection("jdbc:h2:mem:help_migration;MODE=PostgreSQL");
				var sql = database.createStatement()) {
			ScriptUtils.executeSqlScript(database, new ClassPathResource("db/migration/V400__help.sql"));

			sql.executeUpdate("""
					insert into help_posts
							(id, author_id, neighbourhood_id, type, title, description, category, status, published_at, version)
					values (1, 1, 10, 'REQUEST', 'Groceries', 'Carry two bags', 'Errands', 'OPEN', current_timestamp, 0)
					""");
			sql.executeUpdate("""
					insert into help_responses (help_post_id, responder_id, message, responded_at, status)
					values (1, 2, 'First response', current_timestamp, 'OFFERED')
					""");

			assertThatThrownBy(() -> sql.executeUpdate("""
					insert into help_responses (help_post_id, responder_id, message, responded_at, status)
					values (1, 2, 'Duplicate response', current_timestamp, 'OFFERED')
					""")).isInstanceOf(SQLIntegrityConstraintViolationException.class);
			assertThatThrownBy(() -> sql.executeUpdate("""
					insert into help_responses (help_post_id, responder_id, message, responded_at, status)
					values (99, 2, 'Missing post', current_timestamp, 'OFFERED')
					""")).isInstanceOf(SQLIntegrityConstraintViolationException.class);
		}
	}
}
