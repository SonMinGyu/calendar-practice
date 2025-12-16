package com.calendar.project.calendar_project.calendar.infrastructure;

import static com.calendar.project.calendar_project.calendar.domain.entity.QEvent.event;

import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPQLQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class EventRepositoryCustomImpl implements EventRepositoryCustom {

    private final JPQLQueryFactory jpqlQueryFactory;

    private BooleanExpression isNotDeleted() {
        return event.isDeleted.eq(Boolean.FALSE);
    }
}
