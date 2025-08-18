package com.example.config;

import com.example.model.User;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;


import javax.sql.DataSource;
import java.sql.ResultSet;

@Configuration
public class SpringBatchH2DBConfig {

    @Bean
    public JdbcCursorItemReader<User> h2Reader(DataSource dataSource) {
        return new JdbcCursorItemReaderBuilder<User>()
                .name("userJdbcReader")
                .dataSource(dataSource)
                .sql("SELECT id, first_name, last_name, email FROM users")
                .rowMapper((ResultSet rs, int rowNum) -> {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setFirstName(rs.getString("first_name"));
                    user.setLastName(rs.getString("last_name"));
                    user.setEmail(rs.getString("email"));
                    return user;
                })
                .build();
    }

    //  WRITER: Just prints users to console
    @Bean
    public ItemWriter<User> userWriter() {
        return users -> {
            for (User user : users) {
                System.out.println("User: " + user.getFirstName() + " - " + user.getEmail());
            }
        };
    }

    @Bean
    public Step userStep(JobRepository jobRepository,
                         PlatformTransactionManager transactionManager,
                         DataSource dataSource) {


        return new StepBuilder("userStep", jobRepository)
                .<User, User>chunk(10, transactionManager)
                .reader(h2Reader(dataSource))
                .writer(userWriter())
                .build();
    }

    // JOB: Starts with the userStep
    @Bean
    public Job userDbJob(JobRepository jobRepository, Step userStep) {
        return new JobBuilder("useDbJob", jobRepository)
                .start(userStep)
                .build();
    }
}
