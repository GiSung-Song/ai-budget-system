package com.budget.ai.batch.processor;

import com.budget.ai.batch.dto.*;
import com.budget.ai.response.CustomException;
import com.budget.ai.response.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DeadLetterProcessor implements ItemProcessor<DeadLetterItem, DeadLetterResult> {

    private final ReportProcessor reportProcessor;
    private final ObjectMapper objectMapper;

    @Override
    public DeadLetterResult process(DeadLetterItem item) throws Exception {
        Object input = item.input();

        if (item.jobName().equals("saveReportJob")) {
            UserReportInput userReportInput = objectMapper.convertValue(input, UserReportInput.class);

            CategoryComparisonResult reportProcessResult = reportProcessor.process(userReportInput);
            return new DeadLetterResult(reportProcessResult, item.id());
        } else if (item.jobName().equals("deleteUserJob")) {
            DeleteUserInput deleteUserInput = objectMapper.convertValue(input, DeleteUserInput.class);
            return new DeadLetterResult(deleteUserInput, item.id());
        } else {
            throw new CustomException(ErrorCode.BATCH_RUN_ERROR);
        }
    }
}
