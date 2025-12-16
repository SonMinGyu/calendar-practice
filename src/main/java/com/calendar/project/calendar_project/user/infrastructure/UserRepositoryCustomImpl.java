package com.calendar.project.calendar_project.user.infrastructure;

import static com.calendar.project.calendar_project.user.domain.entity.QUser.user;

import com.calendar.project.calendar_project.user.domain.entity.User;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPQLQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class UserRepositoryCustomImpl implements UserRepositoryCustom {

    private final JPQLQueryFactory jpqlQueryFactory;

    @Override
    public User findUserByUserId(final String loginId) {
        return jpqlQueryFactory
                .selectFrom(user)
                .where(
                        isNotDeleted(),
                        user.loginId.eq(loginId)
                )
                .fetchOne();
    }

    private BooleanExpression isNotDeleted() {
        return user.isDeleted.eq(Boolean.FALSE);
    }
}
