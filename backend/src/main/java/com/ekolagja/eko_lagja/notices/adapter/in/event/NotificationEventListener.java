package com.ekolagja.eko_lagja.notices.adapter.in.event;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.support.TransactionTemplate;

import com.ekolagja.eko_lagja.notices.application.port.in.CreateNotificationUseCase;
import com.ekolagja.eko_lagja.notices.application.port.out.ResidentDirectory;
import com.ekolagja.eko_lagja.notices.domain.NotificationType;
import com.ekolagja.eko_lagja.shared.events.ComplaintStatusChanged;
import com.ekolagja.eko_lagja.shared.events.HelpPostResponseCreated;
import com.ekolagja.eko_lagja.shared.events.PollClosed;
import com.ekolagja.eko_lagja.shared.events.PollOpened;

@Component
class NotificationEventListener {

	private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

	private final CreateNotificationUseCase createNotification;
	private final ResidentDirectory residents;
	private final TransactionTemplate newTransaction;

	NotificationEventListener(CreateNotificationUseCase createNotification, ResidentDirectory residents,
			PlatformTransactionManager transactionManager) {
		this.createNotification = createNotification;
		this.residents = residents;
		this.newTransaction = new TransactionTemplate(transactionManager);
		this.newTransaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
	}

	@TransactionalEventListener(fallbackExecution = true)
	void on(ComplaintStatusChanged event) {
		notify(NotificationType.COMPLAINT_STATUS_CHANGED, event.residentId(), event.complaintId());
	}

	@TransactionalEventListener
	void on(HelpPostResponseCreated event) {
		notify(NotificationType.HELP_RESPONSE, event.authorId(), event.helpPostId());
	}

	@TransactionalEventListener
	void on(PollOpened event) {
		notifyResidents(NotificationType.POLL_OPENED, event.pollId(), event.createdBy());
	}

	@TransactionalEventListener
	void on(PollClosed event) {
		notifyResidents(NotificationType.POLL_CLOSED, event.pollId(), null);
	}

	private void notifyResidents(NotificationType type, UUID pollId, Long excludedId) {
		try {
			Set<Long> recipients = new HashSet<>(residents.residentIdsIn(Set.of()));
			recipients.remove(excludedId);
			if (recipients.isEmpty()) {
				return;
			}
			Long itemId = pollId.getMostSignificantBits() & Long.MAX_VALUE;
			newTransaction.executeWithoutResult(status -> createNotification.create(type, recipients, itemId));
		} catch (RuntimeException e) {
			log.warn("Could not create a {} notification for poll {}", type, pollId, e);
		}
	}

	private void notify(NotificationType type, Long recipientId, Long itemId) {
		try {
			newTransaction.executeWithoutResult(status -> createNotification.create(type, Set.of(recipientId), itemId));
		} catch (RuntimeException e) {
			log.warn("Could not create a {} notification for item {}", type, itemId, e);
		}
	}
}
