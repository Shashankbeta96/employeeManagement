/*
package org.employeeManagement.employeemanagement.service;

import org.employeeManagement.employeemanagement.entity.Employee;
import org.employeeManagement.employeemanagement.exception.EmployeeNotFoundException;
import org.employeeManagement.employeemanagement.repository.EmployeeRepository;
import org.h2.command.dml.MergeUsing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static tools.jackson.databind.type.LogicalType.Map;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @InjectMocks
    EmployeeService employeeService;

    @Test
    public void getAllEmployees() {
        Employee emp = new Employee();
        Employee emp1 = new Employee();
        emp.setName("Shanavi");
        emp1.setName("Ravi");

        List<Employee> employees = List.of(emp,emp1);
        when(employeeRepository.findAll()).thenReturn(employees);

        List<Employee> result =employeeService.getAllEmployees();

        assertEquals(2,result.size());
        assertEquals("Shanavi",result.get(0).getName());
        assertNotEquals("Sha",result.get(0).getName());

    }
    @Test
    void findEmployeeById_shouldReturnEmployee() {

        Employee employee = new Employee();
        employee.setName("Shashank");

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Employee result = employeeService.findEmployeeById(1L);

        assertEquals("Shashank", result.getName());

        verify(employeeRepository).findById(1L);
    }
    @Test
    void findEmployeeById_shouldThrowExceptionWhenNotFound() {

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.findEmployeeById(99L)
        );

        verify(employeeRepository).findById(99L);
    }

    @Test
    void shouldSaveMultipleEmployeesSuccessfully(){
        Employee emp = new Employee();
        Employee emp1 = new Employee();
        emp.setSalary(2000.0);
        emp.setEmail("Shan@email.com");
        emp.setDepartment("Tech");
        emp.setName("Shanavi");
        emp1.setName("Ravi");
        emp1.setEmail("Ravi@email");
        emp1.setSalary(2000.0);
        emp1.setDepartment("IT");

        when(employeeRepository.save(emp)).thenReturn(emp);
        when(employeeRepository.save(emp1)).thenReturn(emp1);

        Employee result =employeeService.saveEmployee(emp);

        assertEquals("Shanavi", result.getName());
        assertEquals("Tech",result.getDepartment());

        Employee result1 =employeeService.saveEmployee(emp1);

        assertEquals("Ravi", result1.getName());
        assertEquals("IT",result1.getDepartment());

        verify(employeeRepository,times(2)).save(any(Employee.class));

    }
    @Test
    void shouldUpdateEmployeeSuccessfully() {

        // Arrange: Existing employee
        Employee emp = new Employee();
        emp.setId(101L);
        emp.setName("Shanavi");
        emp.setEmail("Shan@email.com");
        emp.setDepartment("Tech");
        emp.setSalary(2000.0);

        // Arrange: Incoming updated employee
        Employee emp1 = new Employee();
        emp1.setName("Shanavi");
        emp1.setEmail("Shan@email.com");
        emp1.setDepartment("IT");
        emp1.setSalary(2000.0);

        when(employeeRepository.findById(101L))
                .thenReturn(Optional.of(emp));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Employee result = employeeService.updateEmployee(101L, emp1);

        // Assert
        assertEquals("Shanavi", result.getName());
        assertEquals("IT", result.getDepartment());
        assertEquals(2000.0, result.getSalary());

        // Verify
        verify(employeeRepository).findById(101L);
        verify(employeeRepository).save(any(Employee.class));
    }
}
*/
