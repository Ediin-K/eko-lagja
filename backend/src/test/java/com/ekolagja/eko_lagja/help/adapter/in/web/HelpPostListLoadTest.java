package com.ekolagja.eko_lagja.help.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.ekolagja.eko_lagja.help.application.port.out.ResidentDirectory;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:help-list-load")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class HelpPostListLoadTest {

	private static final Logger log = LoggerFactory.getLogger(HelpPostListLoadTest.class);
	private static final int RESIDENTS = 100;
	private static final int LOCAL_POSTS = 1_000;
	private static final int PAGE_SIZE = 20;
	private static final int IN_FLIGHT = 10;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@MockitoBean
	private ResidentDirectory residents;

	@Test
	void servesPaginatedLocalPostsWithinTheSadLatencyTarget() throws Exception {
		when(residents.neighbourhoodOf(anyLong())).thenAnswer(invocation -> {
			long id = invocation.getArgument(0);
			return id >= 101L && id <= 200L ? Optional.of(1L) : Optional.empty();
		});

		List<Object[]> rows = new ArrayList<>();
		for (int index = 1; index <= LOCAL_POSTS; index++) {
			rows.add(new Object[] { 101L + (index - 1) % RESIDENTS, 1L, "Local post " + index });
		}
		for (int index = 1; index <= PAGE_SIZE; index++) {
			rows.add(new Object[] { 3L, 2L, "Other neighbourhood " + index });
		}
		jdbc.batchUpdate("""
				insert into help_posts (author_id, neighbourhood_id, type, title, description, category,
					status, published_at, version)
				values (?, ?, 'OFFER', ?, 'Description', 'Category', 'OPEN', current_timestamp, 0)
				""", rows);

		ExecutorService clients = Executors.newFixedThreadPool(IN_FLIGHT);
		try {
			for (int warmup = 0; warmup < IN_FLIGHT; warmup++) {
				readPage(101 + warmup, warmup);
			}

			List<Future<Long>> timings = new ArrayList<>();
			for (int index = 0; index < RESIDENTS; index++) {
				long resident = 101L + index;
				int page = index % (LOCAL_POSTS / PAGE_SIZE);
				timings.add(clients.submit(() -> readPage(resident, page)));
			}
			List<Long> samples = new ArrayList<>();
			for (Future<Long> timing : timings) {
				samples.add(timing.get(15, TimeUnit.SECONDS));
			}
			samples.sort(Long::compareTo);
			long p95Nanos = samples.get((int) Math.ceil(samples.size() * 0.95) - 1);
			double p95Millis = p95Nanos / 1_000_000.0;
			log.info("Help list QS-NF-01: {} residents, {} posts, {} concurrent requests, p95={} ms",
					RESIDENTS, LOCAL_POSTS, IN_FLIGHT, p95Millis);
			assertThat(p95Millis).isLessThan(400);
		} finally {
			clients.shutdownNow();
			jdbc.update("delete from help_posts where neighbourhood_id in (1, 2)");
		}
	}

	private long readPage(long resident, int page) throws Exception {
		long started = System.nanoTime();
		MvcResult result = mvc.perform(get("/api/help-posts")
						.header("X-Stub-User-Id", resident).header("X-Stub-Role", "RESIDENT")
						.param("page", Integer.toString(page)).param("size", Integer.toString(PAGE_SIZE)))
				.andReturn();
		long elapsed = System.nanoTime() - started;
		status().isOk().match(result);
		List<String> titles = JsonPath.read(result.getResponse().getContentAsString(), "$[*].title");
		assertThat(titles).hasSize(PAGE_SIZE).allSatisfy(title -> assertThat(title).startsWith("Local post "));
		return elapsed;
	}
}
