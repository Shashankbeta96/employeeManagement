package org.employeeManagement.employeemanagement.service;

import org.employeeManagement.employeemanagement.entity.EventStatus;
import org.employeeManagement.employeemanagement.entity.OutboxEvent;
import org.employeeManagement.employeemanagement.repository.OutboxEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;


    public OutboxPublisher(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Scheduled(fixedDelay = 10000) // Run every 10 seconds
    public void publishPendingEvents () {

        List<OutboxEvent> events = outboxEventRepository.findByStatus(EventStatus.PENDING);

        for (OutboxEvent event : events) {
            try {
                System.out.println("publishing event" + event.getPayload());

                event.setStatus(EventStatus.PUBLISHED);
                outboxEventRepository.save(event);
            } catch (Exception e) {
                event.setRetryCount(event.getRetryCount() + 1);
                if (event.getRetryCount() >= 3) {
                    event.setStatus(EventStatus.FAILED);
                }
                outboxEventRepository.save(event);
                System.err.println("Failed to publish event: " + event.getEventId());
                System.err.println(e.getMessage());
            }
        }
    }
}
