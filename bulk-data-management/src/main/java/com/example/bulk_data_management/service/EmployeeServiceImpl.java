package com.example.bulk_data_management.service;

import com.example.bulk_data_management.entity.Employee;
import com.example.bulk_data_management.repository.EmployeeRepository;
import com.example.bulk_data_management.exception.EmployeeNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // 1. Bulk Insert
    @Override
    @Transactional
    public List<Employee> saveAllEmployees(List<Employee> employees) {

        if (employees == null || employees.isEmpty()) {
            throw new IllegalArgumentException(
                    "Employee list cannot be empty");
        }

        for (Employee employee : employees) {
            if (employee == null || employee.getId() != null) {
                throw new IllegalArgumentException(
                        "New employees must not contain an ID");
            }
        }

        return employeeRepository.saveAll(employees);
    }

    // 2. Fetch All Employees
    @Override
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {

        return employeeRepository.findAll();
    }

    // 3. Fetch Employee By ID
    @Override
    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id));
    }

    // 4. Insert Single Employee
    @Override
    @Transactional
    public Employee saveEmployee(Employee employee) {

        if (employee == null || employee.getId() != null) {
            throw new IllegalArgumentException(
                    "New employee must not contain an ID");
        }

        return employeeRepository.save(employee);
    }

    // 5. Delete Employee By ID
    @Override
    @Transactional
    public void deleteEmployeeById(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(
                    "Employee not found with ID: " + id);
        }

        employeeRepository.deleteById(id);
    }

    // 6. Bulk Delete
    @Override
    @Transactional
    public void deleteAllEmployees(List<Long> ids) {

        if (ids == null || ids.isEmpty() || ids.contains(null)) {
            throw new IllegalArgumentException(
                    "Valid employee IDs are required");
        }

        Set<Long> uniqueIds = new HashSet<>(ids);

        if (uniqueIds.size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Duplicate employee IDs are not allowed");
        }

        List<Employee> existingEmployees =
                employeeRepository.findAllById(ids);

        if (existingEmployees.size() != ids.size()) {
            throw new EmployeeNotFoundException(
                    "One or more employee IDs do not exist");
        }

        employeeRepository.deleteAllById(ids);
    }

    // 7. Check Employee Exists
    @Override
    @Transactional(readOnly = true)
    public boolean existsEmployeeById(Long id) {

        return employeeRepository.existsById(id);
    }

    // 8. Count Employees
    @Override
    @Transactional(readOnly = true)
    public long countEmployees() {

        return employeeRepository.count();
    }

    // 9. Bulk Update
    @Override
    @Transactional
    public List<Employee> updateAllEmployees(List<Employee> employees) {

        if (employees == null || employees.isEmpty()) {
            throw new IllegalArgumentException(
                    "Employee list cannot be empty");
        }

        Set<Long> ids = new HashSet<>();

        for (Employee employee : employees) {

            if (employee == null || employee.getId() == null) {
                throw new IllegalArgumentException(
                        "Employee ID is required for update");
            }

            if (!ids.add(employee.getId())) {
                throw new IllegalArgumentException(
                        "Duplicate employee ID: " + employee.getId());
            }
        }

        Map<Long, Employee> existingEmployees =
                employeeRepository.findAllById(ids)
                        .stream()
                        .collect(Collectors.toMap(
                                Employee::getId,
                                Function.identity()
                        ));

        if (existingEmployees.size() != ids.size()) {
            throw new EmployeeNotFoundException(
                    "One or more employee IDs do not exist");
        }

        for (Employee employee : employees) {

            Employee existing = existingEmployees.get(employee.getId());

            existing.setName(employee.getName());
            existing.setEmail(employee.getEmail());
            existing.setDepartment(employee.getDepartment());
            existing.setSalary(employee.getSalary());
        }

        return employeeRepository.saveAll(new ArrayList<>(existingEmployees.values()));
    }
}