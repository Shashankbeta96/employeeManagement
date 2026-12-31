package org.employeeManagement.employeemanagement.service;

import org.employeeManagement.employeemanagement.entity.IdempotencyRecord;
import org.employeeManagement.employeemanagement.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class IdempotencyRecoveryService {
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public IdempotencyRecoveryService(IdempotencyRecordRepository idempotencyRecordRepository) {
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<IdempotencyRecord> fetchRecordByKey(String idempotencyKey) {
        return idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);
    }
}
