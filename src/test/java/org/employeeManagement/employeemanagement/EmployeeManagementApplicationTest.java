
package org.employeeManagement.employeemanagement;

import org.employeeManagement.employeemanagement.dto.EmployeeDTO;
import org.employeeManagement.employeemanagement.dto.EmployeeRequestDTO;
import org.employeeManagement.employeemanagement.repository.EmployeeRepository;
import org.employeeManagement.employeemanagement.repository.IdempotencyRecordRepository;
import org.employeeManagement.employeemanagement.repository.OutboxEventRepository;
import org.employeeManagement.employeemanagement.service.EmployeeService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:employee-testdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class EmployeeManagementApplicationTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private IdempotencyRecordRepository idempotencyRecordRepository;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void shouldHandleConcurrentRequestsWithSameIdempotencyKey()
            throws Exception {

        // Arrange
        String idempotencyKey = UUID.randomUUID().toString();

        EmployeeRequestDTO request = new EmployeeRequestDTO();
        request.setName("Shashank");
        request.setEmail("shashank@example.com");
        request.setDepartment("IT");
        request.setSalary(95000.0);

        // Capture initial database counts
        long initialEmployees = employeeRepository.count();
        long initialIdempotency = idempotencyRecordRepository.count();
        long initialOutbox = outboxEventRepository.count();

        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Callable<EmployeeDTO> task = () -> {

                readyLatch.countDown();

                // Wait until both threads are ready
                startLatch.await();

                return employeeService.saveEmployee(
                        request,
                        idempotencyKey
                );
            };

            // Act: submit two concurrent requests
            Future<EmployeeDTO> future1 = executor.submit(task);
            Future<EmployeeDTO> future2 = executor.submit(task);

            assertTrue(
                    readyLatch.await(5, TimeUnit.SECONDS),
                    "Both threads should be ready"
            );

            // Release both threads
            startLatch.countDown();

            EmployeeDTO response1 =
                    future1.get(10, TimeUnit.SECONDS);

            EmployeeDTO response2 =
                    future2.get(10, TimeUnit.SECONDS);

            // Assert: both requests return the same employee
            assertEquals(response1.getId(), response2.getId());

            // Assert: only one record was created in each table
            assertEquals(
                    initialEmployees + 1,
                    employeeRepository.count()
            );

            assertEquals(
                    initialIdempotency + 1,
                    idempotencyRecordRepository.count()
            );

            assertEquals(
                    initialOutbox + 1,
                    outboxEventRepository.count()
            );

        } finally {
            executor.shutdownNow();
        }
    }
}
