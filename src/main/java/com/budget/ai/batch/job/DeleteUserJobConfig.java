package com.budget.ai.batch.job;

import com.budget.ai.batch.dto.DeleteUserInput;
import com.budget.ai.batch.listener.DeadLetterSkipListener;
import com.budget.ai.batch.listener.JobLoggerListener;
import com.budget.ai.batch.listener.StepLoggerListener;
import com.budget.ai.batch.processor.DeleteUserProcessor;
import com.budget.ai.batch.reader.DeleteUserReader;
import com.budget.ai.batch.writer.DeleteUserWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableBatchProcessing
public class DeleteUserJobConfig {

    @Bean
    @Qualifier("deleteUserJob")
    public Job deleteUserJob(JobRepository jobRepository, Step deleteUserStep, JobLoggerListener jobLoggerListener) {
        return new JobBuilder("deleteUserJob", jobRepository)
                .listener(jobLoggerListener)
                .start(deleteUserStep)
                .build();
    }

    @Bean
    @Qualifier("deleteUserStep")
    public Step deleteUserStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            DeleteUserReader deleteUserReader,
            DeleteUserProcessor deleteUserProcessor,
            DeleteUserWriter deleteUserWriter,
            DeadLetterSkipListener deadLetterSkipListener,
            StepLoggerListener stepLoggerListener
    ) {
        return new StepBuilder("deleteUserStep", jobRepository)
                .<DeleteUserInput, DeleteUserInput>chunk(100, transactionManager)
                .reader(deleteUserReader)
                .processor(deleteUserProcessor)
                .writer(deleteUserWriter)

                // Retry
                .faultTolerant()
                .retryLimit(3) // 최대 3회 재시도
                .retry(TransientDataAccessException.class)
                .retry(CannotAcquireLockException.class)

                // Skip
                .skipLimit(5) // 최대 5건까지 Skip
                .skip(DataIntegrityViolationException.class)
                .listener((SkipListener<Object, Object>) deadLetterSkipListener)

                // logging
                .listener(stepLoggerListener)

                .build();
    }
}
