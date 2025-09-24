package com.budget.ai.batch.reader;

import com.budget.ai.batch.dto.DeleteUserInput;
import com.budget.ai.user.UserQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.NonTransientResourceException;
import org.springframework.batch.item.ParseException;
import org.springframework.batch.item.UnexpectedInputException;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteUserReader implements ItemReader<DeleteUserInput> {

    private final UserQueryRepository userQueryRepository;

    private Iterator<DeleteUserInput> userIds;

    @Override
    public DeleteUserInput read() throws Exception, UnexpectedInputException, ParseException, NonTransientResourceException {
        if (userIds == null) {
            List<DeleteUserInput> deleteUserInputs = userQueryRepository.getAllDeletedUserIds()
                    .stream()
                    .map(DeleteUserInput::new)
                    .toList();

            userIds = deleteUserInputs.iterator();
        }

        return userIds.hasNext() ? userIds.next() : null;
    }
}