package com.budget.ai.batch.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.core.scope.context.StepSynchronizationManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DeadLetterSkipListener implements SkipListener<Object, Object> {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public DeadLetterSkipListener(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onSkipInRead(Throwable t) {
        StepExecution stepExecution = StepSynchronizationManager.getContext().getStepExecution();
        saveDeadLetter(null, t, stepExecution);
    }

    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        StepExecution stepExecution = StepSynchronizationManager.getContext().getStepExecution();
        saveDeadLetter(item, t, stepExecution);
    }

    @Override
    public void onSkipInProcess(Object item, Throwable t) {
        StepExecution stepExecution = StepSynchronizationManager.getContext().getStepExecution();
        saveDeadLetter(item, t, stepExecution);
    }

    private void saveDeadLetter(Object item, Throwable throwable, StepExecution stepExecution) {
        String json = null;

        if (item != null) {
            try {
                json = objectMapper.writeValueAsString(item);
            } catch (JsonProcessingException e) {
                json = "{\"error\":\"Failed to serialize item\"}";
            }
        }

        String jobName = stepExecution.getJobExecution().getJobInstance().getJobName();
        Long jobExecutionId = stepExecution.getJobExecution().getId();
        String stepName = stepExecution.getStepName();

        jdbcTemplate.update(
                "INSERT INTO BATCH_DEAD_LETTER(job_name, job_execution_id, step_name, input_data, exception_class, exception_message) VALUES (?, ?, ?, ?, ?, ?)",
                jobName,
                jobExecutionId,
                stepName,
                json,
                throwable.getClass().getName(),
                throwable.getMessage()
        );
    }
}
