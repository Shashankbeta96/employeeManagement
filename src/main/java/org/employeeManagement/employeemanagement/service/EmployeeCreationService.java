package org.employeeManagement.employeemanagement.service;

import org.employeeManagement.employeemanagement.entity.*;
import org.employeeManagement.employeemanagement.repository.EmployeeRepository;
import org.employeeManagement.employeemanagement.repository.IdempotencyRecordRepository;
import org.employeeManagement.employeemanagement.repository.OutboxEventRepository;
import org.springframework.transaction.annotation.Transactional;
import org.employeeManagement.employeemanagement.dto.EmployeeDTO;
import org.employeeManagement.employeemanagement.dto.EmployeeRequestDTO;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class EmployeeCreationService {
    private final EmployeeRepository employeeRepository;

    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public EmployeeCreationService(EmployeeRepository employeeRepository, IdempotencyRecordRepository idempotencyRecordRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.employeeRepository = employeeRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public EmployeeDTO createEmployee(
            EmployeeRequestDTO employeeDTO,
            String idempotencyKey,
            String fingerHash) {

        IdempotencyRecord idempotencyRecord = new IdempotencyRecord();
        idempotencyRecord.setIdempotencyKey(idempotencyKey);
        idempotencyRecord.setRequestHash(fingerHash);
        idempotencyRecord.setStatus(IdempotencyStatus.IN_PROGRESS);
        idempotencyRecord.setCreatedAt(LocalDateTime.now());
        idempotencyRecordRepository.saveAndFlush(idempotencyRecord);

        Employee employee =new Employee();
        employee.setName(employeeDTO.getName());
        employee.setDepartment(employeeDTO.getDepartment());
        employee.setEmail(employeeDTO.getEmail());
        employee.setSalary(employeeDTO.getSalary());

        Employee savedEmployee = employeeRepository.save(employee);
        EmployeeDTO responseDTO = convertToDTO(savedEmployee);

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventId(UUID.randomUUID());
        outboxEvent.setEventType("EMPLOYEE_CREATED");
        outboxEvent.setCreatedAt(LocalDateTime.now());
        outboxEvent.setStatus(EventStatus.PENDING);
        outboxEvent.setPayload(objectMapper.writeValueAsString(responseDTO));
        outboxEventRepository.save(outboxEvent);

        idempotencyRecord.setResponse(objectMapper.writeValueAsString(responseDTO));
        idempotencyRecord.setStatus(IdempotencyStatus.COMPLETED);
        idempotencyRecordRepository.save(idempotencyRecord);

        return responseDTO;


    }

    private EmployeeDTO convertToDTO(Employee employee) {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setDepartment(employee.getDepartment());
        return dto;
    }
}
