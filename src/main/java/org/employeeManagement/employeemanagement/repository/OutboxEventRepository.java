package org.employeeManagement.employeemanagement.repository;

import org.employeeManagement.employeemanagement.entity.EventStatus;
import org.employeeManagement.employeemanagement.entity.OutboxEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

    List<OutboxEvent> findByStatus(EventStatus status);
}
