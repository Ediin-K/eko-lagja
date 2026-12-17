package com.ekolagja.eko_lagja.notices.adapter.in.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

import com.ekolagja.eko_lagja.notices.application.port.in.CreateNotificationUseCase;
import com.ekolagja.eko_lagja.notices.domain.NotificationType;
import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

class NotificationEventListenerTest {

	private static final ComplaintStatusChanged STATUS_CHANGED = new ComplaintStatusChanged(42L, 21L, "RECEIVED",
			"IN_PROGRESS", Instant.parse("2026-12-07T10:00:00Z"));

	private final FakeCreateNotification createNotification = new FakeCreateNotification();
	private final FakeTransactions transactions = new FakeTransactions();
	private final NotificationEventListener listener = new NotificationEventListener(createNotification,
			neighbourhoodIds -> Set.of(1L, 2L, 3L), transactions);

	@Test
	void complaintStatusChangeNotifiesTheResidentWhoSubmittedIt() {
		listener.on(STATUS_CHANGED);

		assertThat(createNotification.type).isEqualTo(NotificationType.COMPLAINT_STATUS_CHANGED);
		assertThat(createNotification.recipientIds).containsExactly(21L);
		assertThat(createNotification.itemId).isEqualTo(42L);
	}

	@Test
	void notificationIsStoredInItsOwnNewTransaction() {
		listener.on(STATUS_CHANGED);

		assertThat(transactions.propagation).isEqualTo(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		assertThat(transactions.committed).isEqualTo(1);
	}

	@Test
	void failedNotificationDoesNotBreakTheStatusChange() {
		createNotification.failure = new IllegalStateException("database is down");

		assertThatNoException().isThrownBy(() -> listener.on(STATUS_CHANGED));
		assertThat(transactions.rolledBack).isEqualTo(1);
		assertThat(transactions.committed).isZero();
	}

	@Test
	void openedPollNotifiesEveryResidentExceptItsCreator() {
		listener.on(new PollOpened(UUID.randomUUID(), "Park?", 2L, LocalDateTime.now()));

		assertThat(createNotification.type).isEqualTo(NotificationType.POLL_OPENED);
		assertThat(createNotification.recipientIds).containsExactlyInAnyOrder(1L, 3L);
		assertThat(createNotification.itemId).isNotNull().isNotNegative();
	}

	@Test
	void closedPollNotifiesEveryResident() {
		listener.on(new PollClosed(UUID.randomUUID(), "Park?", LocalDateTime.now()));

		assertThat(createNotification.type).isEqualTo(NotificationType.POLL_CLOSED);
		assertThat(createNotification.recipientIds).containsExactlyInAnyOrder(1L, 2L, 3L);
	}

	@Test
	void failedPollNotificationDoesNotBreakThePollAction() {
		createNotification.failure = new IllegalStateException("database is down");

		assertThatNoException().isThrownBy(
				() -> listener.on(new PollOpened(UUID.randomUUID(), "Park?", null, LocalDateTime.now())));
	}

	private static class FakeCreateNotification implements CreateNotificationUseCase {

		private RuntimeException failure;
		private NotificationType type;
		private Set<Long> recipientIds;
		private Long itemId;

		@Override
		public void create(NotificationType type, Set<Long> recipientIds, Long itemId) {
			if (failure != null) {
				throw failure;
			}
			this.type = type;
			this.recipientIds = recipientIds;
			this.itemId = itemId;
		}
	}

	private static class FakeTransactions implements PlatformTransactionManager {

		private int propagation = -1;
		private int committed;
		private int rolledBack;

		@Override
		public TransactionStatus getTransaction(TransactionDefinition definition) {
			propagation = definition.getPropagationBehavior();
			return new SimpleTransactionStatus();
		}

		@Override
		public void commit(TransactionStatus status) {
			committed++;
		}

		@Override
		public void rollback(TransactionStatus status) {
			rolledBack++;
		}
	}
}
