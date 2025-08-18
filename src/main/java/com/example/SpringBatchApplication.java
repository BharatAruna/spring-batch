package com.example;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SpringBatchApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringBatchApplication.class, args);
	}
	@Bean
	public CommandLineRunner runJob(JobLauncher jobLauncher, Job job, Job userDbJob) {
		return args -> {
			JobParameters jobParameters = new JobParametersBuilder()
					.addLong("timestamp", System.currentTimeMillis())  // dynamic parameter
					.toJobParameters();

			jobLauncher.run(job, jobParameters);

			jobLauncher.run(userDbJob, jobParameters);
		};
	}
}
