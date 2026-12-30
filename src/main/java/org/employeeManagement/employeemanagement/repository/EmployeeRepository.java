package org.employeeManagement.employeemanagement.repository;

import org.employeeManagement.employeemanagement.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository <Employee,Long> {

}
