package com.budget.ai.batch;

import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
@EnableScheduling
public class BatchScheduler {

    private final JobLauncher jobLauncher;
    private final Job saveReportJob;
    private final Job deleteUserJob;

    public BatchScheduler(JobLauncher jobLauncher,
                          @Qualifier("saveReportJob") Job saveReportJob,
                          @Qualifier("deleteUserJob") Job deleteUserJob) {
        this.jobLauncher = jobLauncher;
        this.saveReportJob = saveReportJob;
        this.deleteUserJob = deleteUserJob;
    }

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * 매달 2일 00:00에 실행
     */
    @Scheduled(cron = "0 0 0 2 * ?", zone = "UTC")
    public void runMonthlyReportJob() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        YearMonth twoMonthsAgo = YearMonth.now(ZoneOffset.UTC).minusMonths(2);
        YearMonth oneMonthAgo = YearMonth.now(ZoneOffset.UTC).minusMonths(1);

        LocalDateTime startDate = twoMonthsAgo.atDay(1).atStartOfDay();
        LocalDateTime endDate = oneMonthAgo.atEndOfMonth().atTime(LocalTime.MAX);

        Map<String, JobParameter<?>> param = new HashMap<>();
        param.put("startDate", new JobParameter(startDate.format(FORMATTER), String.class));
        param.put("endDate", new JobParameter(endDate.format(FORMATTER), String.class));

        JobParameters jobParameters = new JobParameters(param);

        jobLauncher.run(saveReportJob, jobParameters);
    }

    /**
     * 매일 00:00에 실행
     */
    @Scheduled(cron = "0 0 0 * * *")
    public void runDailyDeleteUserJob() throws JobInstanceAlreadyCompleteException, JobExecutionAlreadyRunningException, JobParametersInvalidException, JobRestartException {
        JobParameters jobParameters = new JobParametersBuilder()
                .addLong("timestamp", System.currentTimeMillis())
                .toJobParameters();

        jobLauncher.run(deleteUserJob, jobParameters);
    }
}
