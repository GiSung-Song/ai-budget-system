package com.budget.ai.batch;

import com.budget.ai.batch.dto.BatchFlagDto;
import com.budget.ai.logging.aop.OperationLog;
import com.budget.ai.response.CustomException;
import com.budget.ai.response.ErrorCode;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
public class BatchService {

    private final JobLauncher jobLauncher;
    private final Job reportBatchJob;
    private final Job deleteUserBatchJob;
    private final Job deadLetterRetryJob;

    public BatchService(JobLauncher jobLauncher,
                         @Qualifier("saveReportJob") Job reportBatchJob,
                         @Qualifier("deleteUserJob") Job deleteUserBatchJob,
                         @Qualifier("deadLetterRetryJob") Job deadLetterRetryJob) {
        this.jobLauncher = jobLauncher;
        this.reportBatchJob = reportBatchJob;
        this.deleteUserBatchJob = deleteUserBatchJob;
        this.deadLetterRetryJob = deadLetterRetryJob;
    }

    /**
     * 리포트 생성 배치 수동 실행
     */
    @OperationLog(eventName = "리포트 생성 배치 수동 실행")
    public void runReportBatchJob() {
        YearMonth twoMonthsAgo = YearMonth.now(ZoneOffset.UTC).minusMonths(2);
        YearMonth oneMonthAgo = YearMonth.now(ZoneOffset.UTC).minusMonths(1);

        LocalDateTime startDate = twoMonthsAgo.atDay(1).atStartOfDay();
        LocalDateTime endDate = oneMonthAgo.atEndOfMonth().atTime(LocalTime.MAX);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
        String startDateStr = startDate.format(formatter);
        String endDateStr = endDate.format(formatter);

        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .addString("startDate", startDateStr)
                .addString("endDate", endDateStr)
                .toJobParameters();

        try {
            JobExecution jobExecution = jobLauncher.run(reportBatchJob, jobParameters);
        } catch (Exception e) {
            throw new CustomException(ErrorCode.BATCH_RUN_ERROR);
        }
    }

    /**
     * 배치 실패한 작업들 수동 재실행
     */
    @OperationLog(eventName = "배치 실패 건 수동 실행")
    public void runDeadLetterBatchJob(BatchFlagDto dto) {
        String jobName = switch (dto.jobType()) {
            case REPORT -> reportBatchJob.getName();
            case DELETE_USER -> deleteUserBatchJob.getName();
        };

        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .addString("jobName", jobName)
                .toJobParameters();

        try {
            JobExecution jobExecution = jobLauncher.run(deadLetterRetryJob, jobParameters);
        } catch (Exception e) {
            throw new CustomException(ErrorCode.BATCH_RUN_ERROR);
        }
    }

    /**
     * 회원 탈퇴 배치 수동 실행
     */
    @OperationLog(eventName = "리포트 생성 배치 수동 실행")
    public void runDeleteUserBatchJob() {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        try {
            JobExecution jobExecution = jobLauncher.run(reportBatchJob, jobParameters);
        } catch (Exception e) {
            throw new CustomException(ErrorCode.BATCH_RUN_ERROR);
        }
    }
}
