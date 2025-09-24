package com.budget.ai.batch;

import com.budget.ai.testsupport.TestDataFactory;
import com.budget.ai.user.User;
import com.budget.ai.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
public class DeleteUserJobTest {

    static MySQLContainer<?> E2E_MYSQL = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("e2edb")
            .withUsername("root")
            .withPassword("password");

    @DynamicPropertySource
    static void registerMySQL(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", E2E_MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", E2E_MYSQL::getUsername);
        registry.add("spring.datasource.password", E2E_MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", E2E_MYSQL::getDriverClassName);
    }

    static {
        E2E_MYSQL.start();
    }

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("deleteUserJob")
    private Job deleteUserJob;

    @Autowired
    private TestDataFactory testDataFactory;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() throws NoSuchFieldException, IllegalAccessException {
        User tester1 = testDataFactory.createUser("테스터1", "tester1@email.com", "rawPassword");
        User tester2 = testDataFactory.createUser("테스터2", "tester2@email.com", "rawPassword");
        User tester3 = testDataFactory.createUser("테스터3", "tester3@email.com", "rawPassword");
        testDataFactory.createUser("댄서", "dancer@email.com", "rawPassword");

        Field deletedAtField = User.class.getDeclaredField("deletedAt");

        deletedAtField.setAccessible(true);
        deletedAtField.set(tester1, LocalDateTime.now().minusDays(50));
        deletedAtField.set(tester2, LocalDateTime.now().minusDays(40));
        deletedAtField.set(tester3, LocalDateTime.now().minusDays(35));

        userRepository.saveAll(List.of(tester1, tester2, tester3));
    }

    @Test
    void 회원_삭제_배치_테스트() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        JobExecution jobExecution = jobLauncher.run(deleteUserJob, jobParameters);

        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(userRepository.findAll()).hasSize(1);
    }

}
