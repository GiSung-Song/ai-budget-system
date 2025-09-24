package com.budget.ai.batch.writer;

import com.budget.ai.batch.dto.CategoryComparisonResult;
import com.budget.ai.batch.dto.DeadLetterResult;
import com.budget.ai.batch.dto.DeleteUserInput;
import com.budget.ai.card.CardRepository;
import com.budget.ai.report.ReportService;
import com.budget.ai.transaction.TransactionRepository;
import com.budget.ai.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DeadLetterWriter implements ItemWriter<DeadLetterResult>, StepExecutionListener {

    private final ReportService reportService;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private StepExecution stepExecution;

    @Override
    public void write(Chunk<? extends DeadLetterResult> chunk) throws Exception {
        List<? extends DeadLetterResult> items = chunk.getItems();

        List<CategoryComparisonResult> reportsResults = items.stream()
                .map(DeadLetterResult::result)
                .filter(r -> r instanceof CategoryComparisonResult)
                .map(r -> (CategoryComparisonResult) r)
                .toList();

        reportService.saveOrUpdateReports(reportsResults);

        items.stream()
                .map(DeadLetterResult::result)
                .filter(r -> r instanceof DeleteUserInput)
                .map(r -> ((DeleteUserInput) r).userId())
                .forEach(userId -> {
                    transactionRepository.deleteAllByUserId(userId);
                    cardRepository.deleteAllByUserId(userId);
                    userRepository.deleteById(userId);
                });

        List<Long> successIds = stepExecution.getExecutionContext()
                .get("successDeadLetterIds", List.class);

        if (successIds == null) successIds = new ArrayList<>();

        for (DeadLetterResult item : items) {
            successIds.add(item.deadLetterId());
        }

        stepExecution.getExecutionContext().put("successDeadLetterIds", successIds);
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {
        return null;
    }
}