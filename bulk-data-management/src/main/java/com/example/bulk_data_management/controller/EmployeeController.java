package com.example.bulk_data_management.controller;

import com.example.bulk_data_management.dto.EmployeeRequest;
import com.example.bulk_data_management.entity.Employee;
import com.example.bulk_data_management.service.EmployeeService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@Validated
@CrossOrigin(origins = "http://localhost:3000")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Convert EmployeeRequest DTO to Employee Entity
    private Employee convertToEntity(EmployeeRequest request) {

        Employee employee = new Employee();

        employee.setId(request.getId());
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setSalary(request.getSalary());

        return employee;
    }

    // 1. Bulk Insert
    @PostMapping("/bulk")
    public ResponseEntity<List<Employee>> saveAllEmployees(
            @RequestBody @NotEmpty
            List<@NotNull @Valid EmployeeRequest> requests) {

        List<Employee> employees = requests.stream()
                .map(this::convertToEntity)
                .toList();

        List<Employee> savedEmployees =
                employeeService.saveAllEmployees(employees);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedEmployees);
    }

    // 2. Fetch All Employees
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {

        return ResponseEntity.ok(
                employeeService.getAllEmployees()
        );
    }

    // 3. Fetch Employee By ID
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                employeeService.getEmployeeById(id)
        );
    }

    // 4. Insert Single Employee
    @PostMapping
    public ResponseEntity<Employee> saveEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        Employee employee = convertToEntity(request);

        Employee savedEmployee =
                employeeService.saveEmployee(employee);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedEmployee);
    }

    // 5. Delete Employee By ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployeeById(
            @PathVariable @Positive Long id) {

        employeeService.deleteEmployeeById(id);

        return ResponseEntity.noContent().build();
    }

    // 6. Bulk Delete
    @DeleteMapping("/bulk")
    public ResponseEntity<Void> deleteAllEmployees(
            @RequestBody @NotEmpty
            List<@NotNull @Positive Long> ids) {

        employeeService.deleteAllEmployees(ids);

        return ResponseEntity.noContent().build();
    }

    // 7. Check Employee Exists
    @GetMapping("/{id}/exists")
    public ResponseEntity<Boolean> existsEmployeeById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                employeeService.existsEmployeeById(id)
        );
    }

    // 8. Count Employees
    @GetMapping("/count")
    public ResponseEntity<Long> countEmployees() {

        return ResponseEntity.ok(
                employeeService.countEmployees()
        );
    }

    // 9. Bulk Update
    @PutMapping("/bulk")
    public ResponseEntity<List<Employee>> updateAllEmployees(
            @RequestBody @NotEmpty
            List<@NotNull @Valid EmployeeRequest> requests) {

        List<Employee> employees = requests.stream()
                .map(this::convertToEntity)
                .toList();

        return ResponseEntity.ok(
                employeeService.updateAllEmployees(employees)
        );
    }
}