package com.budget.ai.batch.writer;

import com.budget.ai.batch.dto.DeleteUserInput;
import com.budget.ai.card.CardRepository;
import com.budget.ai.transaction.TransactionRepository;
import com.budget.ai.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DeleteUserWriter implements ItemWriter<DeleteUserInput> {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;

    @Override
    public void write(Chunk<? extends DeleteUserInput> chunk) throws Exception {
        List<? extends DeleteUserInput> userIds = chunk.getItems();

        for (DeleteUserInput input : userIds) {
            Long userId = input.userId();

            // 거래 내역 삭제
            transactionRepository.deleteAllByUserId(userId);

            // 카드 삭제
            cardRepository.deleteAllByUserId(userId);

            // 회원 삭제
            userRepository.deleteById(userId);
        }
    }
}
