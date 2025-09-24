package com.budget.ai.batch.reader;

import com.budget.ai.batch.dto.DeadLetterItem;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@StepScope
@Component
@RequiredArgsConstructor
public class DeadLetterReader implements ItemReader<DeadLetterItem> {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("#{jobParameters['jobName']}")
    private String jobName;

    private List<DeadLetterItem> items;
    private int index = 0;

    @Override
    public DeadLetterItem read() throws Exception {
        if (items == null) {
            items = jdbcTemplate.query(
                    "SELECT id, input_data FROM BATCH_DEAD_LETTER WHERE job_name = ? ORDER BY created_at ASC",
                    (rs, rowNum) -> {
                        String json = rs.getString("input_data");
                        Object input;
                        try {
                            input = objectMapper.readValue(json, Object.class);
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException("DeadLetter JSON 파싱 실패", e);
                        }
                        return new DeadLetterItem(rs.getLong("id"), input, jobName);
                    },
                    jobName
            );
        }

        if (index < items.size()) {
            return items.get(index++);
        }

        return null;
    }
}
