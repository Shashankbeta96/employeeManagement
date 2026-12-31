package org.employeeManagement.employeemanagement.service;


import org.employeeManagement.employeemanagement.dto.EmployeeDTO;
import org.employeeManagement.employeemanagement.dto.EmployeeRequestDTO;
import org.employeeManagement.employeemanagement.entity.*;
import org.employeeManagement.employeemanagement.exception.EmployeeNotFoundException;
import org.employeeManagement.employeemanagement.repository.EmployeeRepository;
import org.employeeManagement.employeemanagement.repository.IdempotencyRecordRepository;
import org.employeeManagement.employeemanagement.repository.OutboxEventRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    private final OutboxEventRepository outboxEventRepository;

    private final ObjectMapper objectMapper;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final IdempotencyRecoveryService idempotencyRecoveryService;
    private final EmployeeCreationService employeeCreationService;

    public EmployeeService(EmployeeRepository employeeRepository,
                           OutboxEventRepository outboxEventRepository,
                           ObjectMapper objectMapper,
                           IdempotencyRecordRepository idempotencyRecordRepository,
                           IdempotencyRecoveryService idempotencyRecoveryService, EmployeeCreationService employeeCreationService) {
        this.employeeRepository = employeeRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.idempotencyRecoveryService = idempotencyRecoveryService;
        this.employeeCreationService = employeeCreationService;
    }

    public EmployeeDTO saveEmployee(EmployeeRequestDTO employeeDTO, String idempotencyKey) {

        String fingerHash = generateFingerHelper(employeeDTO);

        Optional<IdempotencyRecord> existingRecord = idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);
        if (existingRecord.isPresent()) {
            IdempotencyRecord record = existingRecord.get();
            if (!Objects.equals(record.getRequestHash(), fingerHash)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Idempotency key reused with a different request."
                );
            }
            if (record.getStatus() == IdempotencyStatus.IN_PROGRESS) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Request with idempotency key " + idempotencyKey + " is already in progress."
                );
            }else if(record.getStatus()==IdempotencyStatus.COMPLETED){
                return objectMapper.readValue(record.getResponse(), EmployeeDTO.class); //writevalueasstring used to coonvert the object into string

            }else if (record.getStatus() == IdempotencyStatus.FAILED) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "The original request failed."
                );
            }
        }

        try {
            return employeeCreationService.createEmployee(employeeDTO, idempotencyKey, fingerHash);
        } catch (DataIntegrityViolationException e) {
            Optional<IdempotencyRecord> savedRecord = idempotencyRecoveryService.fetchRecordByKey(idempotencyKey);
            if(savedRecord.isPresent()){
                if (!Objects.equals(savedRecord.get().getRequestHash(), fingerHash)) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Idempotency key reused with a different request."
                    );
                }
                if(savedRecord.get().getStatus()==IdempotencyStatus.COMPLETED){
                    return objectMapper.readValue(savedRecord.get().getResponse(), EmployeeDTO.class); //writevalueasstring used to coonvert the object into string

                }
            }
            throw e;
        }
    }

    @Transactional(readOnly=true)
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable){
         return employeeRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    @Transactional(readOnly = true)
    public Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found with ID: " + id));
    }

    @Transactional
    public Employee updateEmployee(Long Id,Employee employee) {
        Employee emp = employeeRepository.findById(Id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found" + Id));

        emp.setName(employee.getName());
        emp.setEmail(employee.getEmail());
        emp.setDepartment(employee.getDepartment());
        emp.setSalary(employee.getSalary());

        return employeeRepository.save(emp);
    }

    @Transactional
    public  Employee updateEmployeeRecord (Long Id, Map<String,Object> Value){

        Employee emp = employeeRepository.findById(Id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found" + Id));

        Value.forEach((keys,Values)->{
            switch (keys) {
                case "name" -> emp.setName((String) Values);
                case "email" -> emp.setEmail((String) Values);
                case "department" -> emp.setDepartment((String) Values);
                case "salary" -> emp.setSalary(((Number) Values).doubleValue());
                default -> throw new IllegalArgumentException("Invalid field: " + keys);
            }
        });

        return employeeRepository.save(emp);
    }

    @Transactional
    public void deleteEmpById(Long Id){
        Employee emp = employeeRepository.findById(Id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found" + Id));
        employeeRepository.delete(emp);
    }

    private EmployeeDTO convertToDTO(Employee  employee){

        EmployeeDTO empDTO=new EmployeeDTO();

        empDTO.setName(employee.getName());
        empDTO.setDepartment(employee.getDepartment());
        empDTO.setId(employee.getId());

        return empDTO;
    }

    private String generateFingerHelper(EmployeeRequestDTO employeeRequestDTO) {


       try{
           String fingerPrint = objectMapper.writeValueAsString(employeeRequestDTO);
           MessageDigest digest=MessageDigest.getInstance("SHA-256");
           System.out.println("digest: " + digest);
        byte[] hashbytes = digest.digest(fingerPrint.getBytes(StandardCharsets.UTF_8));

           System.out.println("hashbytes: " + hashbytes);

           return HexFormat.of().formatHex(hashbytes);

    } catch ( NoSuchAlgorithmException e) {
           throw new RuntimeException("Error generating fingerprint", e);

       }
    }


}
