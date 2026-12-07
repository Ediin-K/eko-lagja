package com.ekolagja.eko_lagja;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

class ModuleBoundariesTest {

	private static final Path SOURCES = Path.of("src/main/java/com/ekolagja/eko_lagja");

	private static final String BASE = "com.ekolagja.eko_lagja.";

	private static final Set<String> NOT_MODULES = Set.of("shared", "config");

	private static final List<String> KNOWN_EXCEPTIONS = List.of(
			"complaints/adapter/in/notices/ComplaintAccessAdapter.java -> notices.application.port.out.ComplaintAccess");

	private static final Pattern COMMENTS_AND_LITERALS = Pattern.compile(
			"\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\\\n])*+\"|'(?:\\\\.|[^'\\\\\\n])*+'|//[^\\n]*|/\\*[\\s\\S]*?\\*/");

	private static final Pattern PACKAGE_LINE = Pattern.compile("(?m)^\\s*package\\s[^;]*;");

	private static final Pattern PROJECT_REFERENCE = Pattern.compile(
			"(?<![\\w.])com\\.ekolagja\\.eko_lagja((?:\\.\\w+)+(?:\\.\\*)?)");

	private static final Pattern IMPORT = Pattern.compile("(?m)^\\s*import\\s+(?:static\\s+)?([\\w.*]+)\\s*;");

	private static final Pattern QUALIFIED_LIBRARY_NAME = Pattern.compile(
			"(?<![\\w.])(?:com|org|net|io|jakarta|javax|lombok)(?:\\.\\w+)+(?:\\.\\*)?");

	@Test
	void findsTheModules() {
		assertThat(modules(sources())).contains("complaints", "notices", "polls");
	}

	@Test
	void modulesUseEachOtherOnlyThroughTheirPublicTypes() {
		assertThat(crossModuleUses(sources()))
				.as("uses of another module's internal classes")
				.containsExactlyInAnyOrderElementsOf(KNOWN_EXCEPTIONS);
	}

	@Test
	void domainIsPlainJava() {
		assertThat(impureDomainUses(sources())).as("domain classes using something else than plain Java").isEmpty();
	}

	@Test
	void applicationDoesNotDependOnAdapters() {
		assertThat(applicationUsesOfAdapters(sources())).as("application classes using an adapter").isEmpty();
	}

	@Test
	void sharedPartDoesNotDependOnModules() {
		assertThat(sharedUsesOfModules(sources())).as("shared classes using a module").isEmpty();
	}

	@Test
	void sharedEventsArePlainJava() {
		assertThat(impureEventUses(sources())).as("shared events using something else than plain Java").isEmpty();
	}

	@Test
	void reportsAnotherModulesInternalClasses() {
		Map<String, String> sample = Map.of(
				"polls/application/service/A.java", """
						package com.ekolagja.eko_lagja.polls.application.service;
						import com.ekolagja.eko_lagja.notices.domain.Notice;
						import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
						import com.ekolagja.eko_lagja.notices.*;
						class A { com.ekolagja.eko_lagja.notices.NoticesConfiguration configuration; }
						""",
				"notices/adapter/in/web/B.java", """
						package com.ekolagja.eko_lagja.notices.adapter.in.web;
						import com.ekolagja.eko_lagja.complaints.ComplaintsApi;
						import com.ekolagja.eko_lagja.complaints.AttachmentFile.Kind;
						import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;
						import com.ekolagja.eko_lagja.notices.domain.Notice;
						// com.ekolagja.eko_lagja.polls.domain.Poll
						class B { String text = "com.ekolagja.eko_lagja.polls.domain.Vote"; }
						""",
				"complaints/C.java", "package com.ekolagja.eko_lagja.complaints;",
				"polls/D.java", "package com.ekolagja.eko_lagja.polls;");

		assertThat(crossModuleUses(sample)).containsExactlyInAnyOrder(
				"polls/application/service/A.java -> notices.domain.Notice",
				"polls/application/service/A.java -> complaints.domain.ComplaintStatus.RECEIVED",
				"polls/application/service/A.java -> notices.*",
				"polls/application/service/A.java -> notices.NoticesConfiguration");
	}

	@Test
	void reportsFrameworkAndOuterLayersInTheDomain() {
		Map<String, String> sample = Map.of("polls/domain/A.java", """
				package com.ekolagja.eko_lagja.polls.domain;
				import java.util.List;
				import jakarta.persistence.Entity;
				import com.ekolagja.eko_lagja.polls.application.port.out.Polls;
				import com.ekolagja.eko_lagja.polls.domain.Vote;
				@org.springframework.stereotype.Component
				class A {}
				""");

		assertThat(impureDomainUses(sample)).containsExactlyInAnyOrder(
				"polls/domain/A.java -> jakarta.persistence.Entity",
				"polls/domain/A.java -> com.ekolagja.eko_lagja.polls.application.port.out.Polls",
				"polls/domain/A.java -> org.springframework.stereotype.Component");
	}

	@Test
	void reportsAdaptersInTheApplicationAndModulesInTheSharedPart() {
		Map<String, String> sample = Map.of(
				"polls/application/service/A.java", """
						import com.ekolagja.eko_lagja.polls.adapter.in.web.VoteRequest;
						import com.ekolagja.eko_lagja.polls.domain.Poll;
						""",
				"shared/events/B.java", """
						import java.time.Instant;
						import org.springframework.context.ApplicationEvent;
						import com.ekolagja.eko_lagja.polls.domain.Poll;
						""");

		assertThat(applicationUsesOfAdapters(sample))
				.containsExactly("polls/application/service/A.java -> polls.adapter.in.web.VoteRequest");
		assertThat(sharedUsesOfModules(sample))
				.containsExactly("shared/events/B.java -> polls.domain.Poll");
		assertThat(impureEventUses(sample)).containsExactlyInAnyOrder(
				"shared/events/B.java -> org.springframework.context.ApplicationEvent",
				"shared/events/B.java -> com.ekolagja.eko_lagja.polls.domain.Poll");
	}

	private static List<String> crossModuleUses(Map<String, String> sources) {
		Set<String> modules = modules(sources);
		return violations(sources, (path, reference) -> {
			String[] parts = reference.split("\\.");
			return modules.contains(topFolder(path))
					&& modules.contains(parts[0])
					&& !parts[0].equals(topFolder(path))
					&& !isPublicType(parts);
		});
	}

	private static boolean isPublicType(String[] parts) {
		return parts.length > 1
				&& !parts[1].isEmpty()
				&& Character.isUpperCase(parts[1].charAt(0))
				&& !parts[1].endsWith("Configuration");
	}

	private static List<String> applicationUsesOfAdapters(Map<String, String> sources) {
		return violations(sources, (path, reference) -> path.startsWith(topFolder(path) + "/application/")
				&& reference.matches("\\w+\\.adapter(\\..*)?"));
	}

	private static List<String> sharedUsesOfModules(Map<String, String> sources) {
		Set<String> modules = modules(sources);
		return violations(sources, (path, reference) -> NOT_MODULES.contains(topFolder(path))
				&& modules.contains(reference.split("\\.")[0]));
	}

	private static List<String> impureDomainUses(Map<String, String> sources) {
		return sources.entrySet().stream()
				.filter(source -> source.getKey().startsWith(topFolder(source.getKey()) + "/domain/"))
				.flatMap(source -> usesOutside(source, BASE + topFolder(source.getKey()) + ".domain."))
				.toList();
	}

	private static List<String> impureEventUses(Map<String, String> sources) {
		return sources.entrySet().stream()
				.filter(source -> source.getKey().startsWith("shared/events/"))
				.flatMap(source -> usesOutside(source, BASE + "shared.events."))
				.toList();
	}

	private static Stream<String> usesOutside(Map.Entry<String, String> source, String ownPackage) {
		String code = code(source.getValue());
		return Stream.concat(
						IMPORT.matcher(code).results().map(match -> match.group(1)),
						QUALIFIED_LIBRARY_NAME.matcher(code).results().map(match -> match.group()))
				.filter(name -> !name.startsWith("java.") && !name.startsWith(ownPackage))
				.distinct()
				.map(name -> source.getKey() + " -> " + name);
	}

	private static List<String> violations(Map<String, String> sources, Rule rule) {
		return sources.entrySet().stream()
				.flatMap(source -> PROJECT_REFERENCE.matcher(code(source.getValue())).results()
						.map(match -> match.group(1).substring(1))
						.filter(reference -> rule.isBrokenBy(source.getKey(), reference))
						.distinct()
						.map(reference -> source.getKey() + " -> " + reference))
				.toList();
	}

	private static String code(String source) {
		String withoutText = COMMENTS_AND_LITERALS.matcher(source).replaceAll(" ");
		return PACKAGE_LINE.matcher(withoutText).replaceAll("");
	}

	private static Set<String> modules(Map<String, String> sources) {
		return sources.keySet().stream()
				.filter(path -> path.contains("/"))
				.map(ModuleBoundariesTest::topFolder)
				.filter(folder -> !NOT_MODULES.contains(folder))
				.collect(Collectors.toSet());
	}

	private static String topFolder(String path) {
		int slash = path.indexOf('/');
		return slash < 0 ? "" : path.substring(0, slash);
	}

	private static Map<String, String> sources() {
		try (Stream<Path> files = Files.walk(SOURCES)) {
			return files
					.filter(file -> file.toString().endsWith(".java"))
					.collect(Collectors.toMap(
							file -> SOURCES.relativize(file).toString().replace('\\', '/'),
							ModuleBoundariesTest::read,
							(first, second) -> first,
							TreeMap::new));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static String read(Path file) {
		try {
			return Files.readString(file);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private interface Rule {

		boolean isBrokenBy(String path, String reference);
	}
}
