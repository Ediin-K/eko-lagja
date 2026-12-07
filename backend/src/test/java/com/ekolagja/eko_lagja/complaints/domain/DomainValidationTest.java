package com.ekolagja.eko_lagja.complaints.domain;

import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.IN_PROGRESS;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RECEIVED;
import static com.ekolagja.eko_lagja.complaints.domain.ComplaintStatus.RESOLVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import com.ekolagja.eko_lagja.complaints.domain.InvalidComplaintException.Reason;

class DomainValidationTest {

	private static final Instant NOW = Instant.parse("2026-11-19T09:00:00Z");

	@Test
	void statusChangeNeedsBothStatusesAndTime() {
		assertThatNullPointerException().isThrownBy(() -> new StatusChange(null, IN_PROGRESS, NOW, null));
		assertThatNullPointerException().isThrownBy(() -> new StatusChange(RECEIVED, null, NOW, null));
		assertThatNullPointerException().isThrownBy(() -> new StatusChange(RECEIVED, IN_PROGRESS, null, null));
	}

	@Test
	void statusChangeStoresBlankNoteAsNoNote() {
		assertThat(new StatusChange(RECEIVED, IN_PROGRESS, NOW, "   ").note()).isNull();
	}

	@Test
	void statusChangeRemovesSpacesAroundNote() {
		assertThat(new StatusChange(RESOLVED, IN_PROGRESS, NOW, "  Still broken \n").note())
				.isEqualTo("Still broken");
	}

	@Test
	void statusChangeNoteUpToTheLimitIsAccepted() {
		String note = "n".repeat(StatusChange.NOTE_MAX_LENGTH);

		assertThat(new StatusChange(RESOLVED, IN_PROGRESS, NOW, "  " + note + "  ").note()).isEqualTo(note);
	}

	@Test
	void statusChangeNoteLongerThanTheLimitNamesTheField() {
		assertThatThrownBy(() -> new StatusChange(RESOLVED, IN_PROGRESS, NOW, "n".repeat(1001)))
				.isInstanceOfSatisfying(InvalidComplaintException.class, exception -> {
					assertThat(exception.getField()).isEqualTo("note");
					assertThat(exception.getReason()).isEqualTo(InvalidComplaintException.Reason.TOO_LONG);
				});
	}

	@Test
	void categoryNeedsNameDescriptionAndDepartment() {
		assertThatIllegalArgumentException().isThrownBy(() -> new ComplaintCategory(1L, " ", "Potholes", 3L));
		assertThatIllegalArgumentException().isThrownBy(() -> new ComplaintCategory(1L, "Roads", null, 3L));
		assertThatNullPointerException().isThrownBy(() -> new ComplaintCategory(1L, "Roads", "Potholes", null));
	}

	@Test
	void newCategoryHasNoIdYet() {
		ComplaintCategory category = new ComplaintCategory(null, "Roads", "Potholes and broken pavements", 3L);

		assertThat(category.id()).isNull();
	}

	@Test
	void officialResponseNeedsTextAndTime() {
		assertThatIllegalArgumentException().isThrownBy(() -> new OfficialResponse("", NOW));
		assertThatNullPointerException().isThrownBy(() -> new OfficialResponse("Repaired on Monday.", null));
	}

	@Test
	void internalNoteNeedsTextTimeAndAuthor() {
		assertThatIllegalArgumentException().isThrownBy(() -> new InternalNote(null, NOW, 4L));
		assertThatNullPointerException().isThrownBy(() -> new InternalNote("Call the contractor", null, 4L));
		assertThatNullPointerException().isThrownBy(() -> new InternalNote("Call the contractor", NOW, null));
	}

	@Test
	void officialResponseTextIsTrimmedAndLimited() {
		String text = "r".repeat(OfficialResponse.TEXT_MAX_LENGTH);

		assertThat(new OfficialResponse("  " + text + "\n", NOW).text()).isEqualTo(text);
		assertInvalidText(Reason.TOO_LONG, () -> new OfficialResponse(text + "r", NOW));
		assertInvalidText(Reason.MISSING, () -> new OfficialResponse(" ", NOW));
	}

	@Test
	void internalNoteTextIsTrimmedAndLimited() {
		String text = "n".repeat(InternalNote.TEXT_MAX_LENGTH);

		assertThat(new InternalNote(" " + text + " ", NOW, 4L).text()).isEqualTo(text);
		assertInvalidText(Reason.TOO_LONG, () -> new InternalNote(text + "n", NOW, 4L));
		assertInvalidText(Reason.MISSING, () -> new InternalNote("\t", NOW, 4L));
	}

	private static void assertInvalidText(Reason reason, ThrowingCallable call) {
		assertThatThrownBy(call).isInstanceOfSatisfying(InvalidComplaintException.class, exception -> {
			assertThat(exception.getField()).isEqualTo("text");
			assertThat(exception.getReason()).isEqualTo(reason);
		});
	}

	@Test
	void categoryTextIsStrippedAndLimited() {
		ComplaintCategory category = ComplaintCategory.create("  Roads  ", "  Potholes  ", 3L);

		assertThat(category.id()).isNull();
		assertThat(category.name()).isEqualTo("Roads");
		assertThat(category.description()).isEqualTo("Potholes");
		assertCategoryProblem("name", InvalidComplaintException.Reason.TOO_LONG,
				() -> ComplaintCategory.create("n".repeat(101), "Potholes", 3L));
		assertCategoryProblem("description", InvalidComplaintException.Reason.TOO_LONG,
				() -> ComplaintCategory.create("Roads", "d".repeat(501), 3L));
		assertCategoryProblem("departmentId", InvalidComplaintException.Reason.MISSING,
				() -> ComplaintCategory.create("Roads", "Potholes", null));
	}

	@Test
	void refusedCategoryUpdateChangesNothing() {
		ComplaintCategory category = new ComplaintCategory(1L, "Roads", "Potholes", 3L);

		assertCategoryProblem("description", InvalidComplaintException.Reason.MISSING,
				() -> category.update("Water", " ", 2L));
		assertCategoryProblem("departmentId", InvalidComplaintException.Reason.MISSING,
				() -> category.update("Water", "Leaks", null));
		assertThat(category.name()).isEqualTo("Roads");
		assertThat(category.description()).isEqualTo("Potholes");
		assertThat(category.departmentId()).isEqualTo(3L);

		category.update("Water", "Leaks", 2L);

		assertThat(category.name()).isEqualTo("Water");
		assertThat(category.description()).isEqualTo("Leaks");
		assertThat(category.departmentId()).isEqualTo(2L);
	}

	private static void assertCategoryProblem(String field, InvalidComplaintException.Reason reason,
			org.assertj.core.api.ThrowableAssert.ThrowingCallable call) {
		org.assertj.core.api.Assertions.assertThatThrownBy(call)
				.isInstanceOfSatisfying(InvalidComplaintException.class, exception -> {
					assertThat(exception.getField()).isEqualTo(field);
					assertThat(exception.getReason()).isEqualTo(reason);
				});
	}
}
