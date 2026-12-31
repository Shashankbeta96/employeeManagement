package org.employeeManagement.employeemanagement.controller;

import jakarta.validation.Valid;
import org.employeeManagement.employeemanagement.dto.EmployeeDTO;
import org.employeeManagement.employeemanagement.dto.EmployeeRequestDTO;
import org.employeeManagement.employeemanagement.entity.Employee;
import org.employeeManagement.employeemanagement.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/employees") //class level apicalling
public class EmployeeController {

    private final EmployeeService empService;

    public EmployeeController(EmployeeService empService) {
        this.empService = empService;
    }

    @PostMapping//handles http post request
    public EmployeeDTO saveEmployee(@RequestBody @Valid EmployeeRequestDTO employeeDTO, @RequestHeader("Idempotency-Key") String idempotencyKey) { //request body converts the json to employee object
        return empService.saveEmployee(employeeDTO, idempotencyKey);
    }

    @GetMapping
    public Page<EmployeeDTO> getEmployees(Pageable pageable){
        return empService.getAllEmployees(pageable);
    }
    @GetMapping("/{id}")
    public Employee findEmployeeById(@PathVariable Long id) {
        return empService.findEmployeeById(id);
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody  Employee employee){
        return empService.updateEmployee(id,employee);
    }


    @PatchMapping("/{id}")
    public Employee updateEmployeeValues(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        return empService.updateEmployeeRecord(id, updates);
    }

    @DeleteMapping("/{id}")
    public String deleteEmpById (@PathVariable Long id){
        empService.deleteEmpById(id);
        return "Employee deleted successfully";

    }


}