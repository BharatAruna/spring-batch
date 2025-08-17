package com.example.config;


import com.example.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.test.JobLauncherTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBatchTest
@SpringBootTest
//@SpringJUnitConfig
//@ContextConfiguration(classes = { SpringBatchConfig.class })
@Import(SpringBatchConfig.class)
public class SpringBatchConfigTest {
    @Autowired
    private JobLauncherTestUtils jobLauncherTestUtils;

    @Autowired
    private Job job;

    @Autowired
    private Step step1;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private SpringBatchConfig config;


    @Test
    public void testReader() throws Exception {
         String s = "test";
        FlatFileItemReader<User> reader = config.reader();
        reader.open(new ExecutionContext());
        User user;
        int count = 0;

        while ((user = reader.read()) != null) {
            assertThat(user.getFirstName()).isNotBlank();
            assertThat(user.getEmail()).contains("@");
            count++;
        }

        assertThat(count).isGreaterThan(0);
    }

    @Test
    void testWriterWritesCorrectly() throws Exception {
        Chunk<User> chunk = new Chunk<>(List.of(new User(1, "John", "Doe", "john@example.com")));
        config.writer().write(chunk);
        // No exception = success
    }

    @Test
    void testStep1IsConfiguredCorrectly() {
        Step step = config.step1(jobRepository, transactionManager);
        assertThat(step.getName()).isEqualTo("step1");
    }

    @Test
    void testJobExecutesSuccessfully() throws Exception {
        JobExecution jobExecution = jobLauncherTestUtils.launchJob();

        assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(jobExecution.getJobInstance().getJobName()).isEqualTo("job");
    }

}
