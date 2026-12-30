import com.example.bulk_data_management.controller.EmployeeController;
import tools.jackson.databind.ObjectMapper;
import com.example.bulk_data_management.entity.Employee;
import com.example.bulk_data_management.exception.EmployeeNotFoundException;
import com.example.bulk_data_management.exception.GlobalExceptionHandler;
import com.example.bulk_data_management.service.EmployeeService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private Employee employee1;
    private Employee employee2;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders
                .standaloneSetup(employeeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();

        employee1 = new Employee(
                1L,
                "Rahul",
                "rahul@gmail.com",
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
    void testSaveAllEmployees() throws Exception {

        List<Employee> employees =
                Arrays.asList(employee1, employee2);

        when(employeeService.saveAllEmployees(any()))
                .thenReturn(employees);

        mockMvc.perform(post("/api/employees/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employees)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Rahul"));

        verify(employeeService).saveAllEmployees(any());
    }

    // 2. Test Fetch All Employees
    @Test
    void testGetAllEmployees() throws Exception {

        when(employeeService.getAllEmployees())
                .thenReturn(Arrays.asList(employee1, employee2));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // 3. Test Fetch Employee By ID
    @Test
    void testGetEmployeeById() throws Exception {

        when(employeeService.getEmployeeById(1L))
                .thenReturn(employee1);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rahul"));
    }

    // 4. Test Employee Not Found
    @Test
    void testEmployeeNotFound() throws Exception {

        when(employeeService.getEmployeeById(99L))
                .thenThrow(new EmployeeNotFoundException(
                        "Employee not found with ID: 99"));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    // 5. Test Single Employee Insert
    @Test
    void testSaveEmployee() throws Exception {

        when(employeeService.saveEmployee(any()))
                .thenReturn(employee1);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Rahul"));
    }

    // 6. Test Single Employee Delete
    @Test
    void testDeleteEmployeeById() throws Exception {

        doNothing().when(employeeService).deleteEmployeeById(1L);

        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployeeById(1L);
    }

    // 7. Test Bulk Delete
    @Test
    void testDeleteAllEmployees() throws Exception {

        List<Long> ids = Arrays.asList(1L, 2L);

        doNothing().when(employeeService)
                .deleteAllEmployees(ids);

        mockMvc.perform(delete("/api/employees/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ids)))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteAllEmployees(ids);
    }

    // 8. Test Employee Exists
    @Test
    void testExistsEmployeeById() throws Exception {

        when(employeeService.existsEmployeeById(1L))
                .thenReturn(true);

        mockMvc.perform(get("/api/employees/1/exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    // 9. Test Count Employees
    @Test
    void testCountEmployees() throws Exception {

        when(employeeService.countEmployees())
                .thenReturn(2L);

        mockMvc.perform(get("/api/employees/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("2"));
    }

    // 10. Test Bulk Update
    @Test
    void testUpdateAllEmployees() throws Exception {

        List<Employee> employees =
                Arrays.asList(employee1, employee2);

        when(employeeService.updateAllEmployees(any()))
                .thenReturn(employees);

        mockMvc.perform(put("/api/employees/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employees)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // 11. Test Empty Bulk Insert
    @Test
    void testEmptyBulkInsert() throws Exception {

        when(employeeService.saveAllEmployees(any()))
                .thenThrow(new IllegalArgumentException(
                        "Employee list cannot be empty"));

        mockMvc.perform(post("/api/employees/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isBadRequest());
    }

    // 12. Test Invalid Email
    @Test
    void testInvalidEmail() throws Exception {

        String invalidEmployee = """
                {
                    "name": "Rahul",
                    "email": "invalid-email",
                    "department": "IT",
                    "salary": 50000
                }
                """;

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEmployee))
                .andExpect(status().isBadRequest());
    }
}
