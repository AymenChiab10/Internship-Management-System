package com.iit.internship.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Observes committed domain events; a mail or in-app notification sender can be added here. */
@Component
public class InternshipNotificationObserver {

    private static final Logger log = LoggerFactory.getLogger(InternshipNotificationObserver.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onInternshipAssigned(InternshipAssignedEvent event) {
        log.info("Internship assignment committed: internshipId={}, title='{}'",
                event.internshipId(), event.internshipTitle());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMeetingScheduled(MeetingScheduledEvent event) {
        log.info("Meeting scheduling committed: meetingId={}, internshipId={}, scheduledAt={}",
                event.meetingId(), event.internshipId(), event.scheduledAt());
    }
}
