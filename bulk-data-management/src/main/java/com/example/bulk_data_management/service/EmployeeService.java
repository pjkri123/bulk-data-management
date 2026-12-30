package com.example.bulk_data_management.service;

import com.example.bulk_data_management.entity.Employee;
import java.util.List;

public interface EmployeeService {

    List<Employee> saveAllEmployees(List<Employee> employees);

    List<Employee> getAllEmployees();

    List<Employee> updateAllEmployees(List<Employee> employees);

    void deleteAllEmployees(List<Long> ids);

    Employee saveEmployee(Employee employee);

    Employee getEmployeeById(Long id);

    void deleteEmployeeById(Long id);

    boolean existsEmployeeById(Long id);

    long countEmployees();
}
