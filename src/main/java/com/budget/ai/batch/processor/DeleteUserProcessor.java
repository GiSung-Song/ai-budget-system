package com.budget.ai.batch.processor;

import com.budget.ai.batch.dto.DeleteUserInput;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class DeleteUserProcessor implements ItemProcessor<DeleteUserInput, DeleteUserInput> {

    @Override
    public DeleteUserInput process(DeleteUserInput item) throws Exception {
        return item;
    }
}
