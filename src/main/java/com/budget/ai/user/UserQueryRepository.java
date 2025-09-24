package com.budget.ai.user;

import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static com.budget.ai.user.QUser.user;

@Repository
@RequiredArgsConstructor
public class UserQueryRepository {
    private final JPAQueryFactory jpaQueryFactory;

    public List<Long> getAllUserId() {
        return jpaQueryFactory
                .select(user.id)
                .from(user)
                .fetch();
    }

    public List<Long> getAllDeletedUserIds() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(30);

        return jpaQueryFactory
                .select(user.id)
                .from(user)
                .where(user.deletedAt.isNotNull()
                        .and(user.deletedAt.lt(threshold)))
                .fetch();
    }
}
