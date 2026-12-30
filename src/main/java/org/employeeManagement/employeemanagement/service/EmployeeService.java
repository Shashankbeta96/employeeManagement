package org.employeeManagement.employeemanagement.service;


import org.employeeManagement.employeemanagement.dto.EmployeeDTO;
import org.employeeManagement.employeemanagement.dto.EmployeeRequestDTO;
import org.employeeManagement.employeemanagement.entity.Employee;
import org.employeeManagement.employeemanagement.exception.EmployeeNotFoundException;
import org.employeeManagement.employeemanagement.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;


    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public EmployeeDTO saveEmployee(EmployeeRequestDTO employeeDTO) {
        Employee employee=new Employee();
        employee.setName(employeeDTO.getName());
        employee.setDepartment(employeeDTO.getDepartment());
        employee.setEmail(employeeDTO.getEmail());
        employee.setSalary(employeeDTO.getSalary());

         return convertToDTO(employeeRepository.save(employee));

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
}
