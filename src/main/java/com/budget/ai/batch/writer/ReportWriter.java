package com.budget.ai.batch.writer;

import com.budget.ai.batch.dto.CategoryComparisonResult;
import com.budget.ai.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReportWriter implements ItemWriter<CategoryComparisonResult> {

    private final ReportService reportService;

    @Override
    public void write(Chunk<? extends CategoryComparisonResult> chunk) throws Exception {
        reportService.saveOrUpdateReports(chunk.getItems());
    }
}
