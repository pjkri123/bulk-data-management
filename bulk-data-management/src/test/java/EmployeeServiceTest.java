import com.example.bulk_data_management.entity.Employee;
import com.example.bulk_data_management.exception.EmployeeNotFoundException;
import com.example.bulk_data_management.repository.EmployeeRepository;

import com.example.bulk_data_management.service.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee1;
    private Employee employee2;

    @BeforeEach
    void setUp() {

        employee1 = new Employee(
                1L,
                "Shiv",
                "shiv@gmail.com",
                "IT",
                new BigDecimal("50000")
        );

        employee2 = new Employee(
                2L,
                "Priya",
                "priya@gmail.com",
                "HR",
                new BigDecimal("45000")
        );
    }

    // 1. Test Bulk Insert
    @Test
    void testSaveAllEmployees() {

        employee1.setId(null);
        employee2.setId(null);

        List<Employee> employees = Arrays.asList(employee1, employee2);

        when(employeeRepository.saveAll(employees))
                .thenReturn(employees);

        List<Employee> result =
                employeeService.saveAllEmployees(employees);

        assertEquals(2, result.size());

        verify(employeeRepository, times(1))
                .saveAll(employees);
    }

    // 2. Test Empty Bulk Insert
    @Test
    void testSaveAllEmployeesWithEmptyList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.saveAllEmployees(
                        Collections.emptyList())
        );

        verify(employeeRepository, never())
                .saveAll(any());
    }

    // 3. Test Fetch All Employees
    @Test
    void testGetAllEmployees() {

        when(employeeRepository.findAll())
                .thenReturn(Arrays.asList(employee1, employee2));

        List<Employee> result =
                employeeService.getAllEmployees();

        assertEquals(2, result.size());

        verify(employeeRepository).findAll();
    }

    // 4. Test Fetch Employee By ID
    @Test
    void testGetEmployeeById() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee1));

        Employee result =
                employeeService.getEmployeeById(1L);

        assertEquals("Shiv", result.getName());

        verify(employeeRepository).findById(1L);
    }

    // 5. Test Employee Not Found
    @Test
    void testGetEmployeeByIdNotFound() {

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(99L)
        );
    }

    // 6. Test Single Employee Insert
    @Test
    void testSaveEmployee() {

        employee1.setId(null);

        when(employeeRepository.save(employee1))
                .thenReturn(employee1);

        Employee result =
                employeeService.saveEmployee(employee1);

        assertNotNull(result);

        verify(employeeRepository).save(employee1);
    }

    // 7. Test Single Employee Delete
    @Test
    void testDeleteEmployeeById() {

        when(employeeRepository.existsById(1L))
                .thenReturn(true);

        employeeService.deleteEmployeeById(1L);

        verify(employeeRepository).deleteById(1L);
    }

    // 8. Test Bulk Delete
    @Test
    void testDeleteAllEmployees() {

        List<Long> ids = Arrays.asList(1L, 2L);

        when(employeeRepository.findAllById(ids))
                .thenReturn(Arrays.asList(employee1, employee2));

        employeeService.deleteAllEmployees(ids);

        verify(employeeRepository).deleteAllById(ids);
    }

    // 9. Test Employee Exists
    @Test
    void testExistsEmployeeById() {

        when(employeeRepository.existsById(1L))
                .thenReturn(true);

        boolean result =
                employeeService.existsEmployeeById(1L);

        assertTrue(result);

        verify(employeeRepository).existsById(1L);
    }

    // 10. Test Count Employees
    @Test
    void testCountEmployees() {

        when(employeeRepository.count())
                .thenReturn(2L);

        long result =
                employeeService.countEmployees();

        assertEquals(2L, result);

        verify(employeeRepository).count();
    }

    // 11. Test Bulk Update
    @Test
    void testUpdateAllEmployees() {

        List<Employee> employees =
                Arrays.asList(employee1, employee2);

        when(employeeRepository.findAllById(any()))
                .thenReturn(employees);

        when(employeeRepository.saveAll(any()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        List<Employee> result =
                employeeService.updateAllEmployees(employees);

        assertEquals(2, result.size());

        verify(employeeRepository).findAllById(any());

        verify(employeeRepository).saveAll(any());
    }

    // 12. Test Bulk Update With Empty List
    @Test
    void testUpdateAllEmployeesWithEmptyList() {

        assertThrows(
                IllegalArgumentException.class,
                () -> employeeService.updateAllEmployees(
                        Collections.emptyList())
        );
    }
}
