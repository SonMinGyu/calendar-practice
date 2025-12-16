package com.calendar.project.calendar_project.calendar.infrastructure;

import static com.calendar.project.calendar_project.calendar.domain.entity.QCalendar.calendar;

import com.calendar.project.calendar_project.calendar.domain.entity.Calendar;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPQLQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class CalendarRepositoryCustomImpl implements CalendarRepositoryCustom {

    private final JPQLQueryFactory jpqlQueryFactory;

    @Override
    public Calendar findCalendarByUserId(final Long userId) {
        return jpqlQueryFactory
                .selectFrom(calendar)
                .where(
                        isNotDeleted(),
                        calendar.userId.eq(userId)
                )
                .fetchOne();
    }

    private BooleanExpression isNotDeleted() {
        return calendar.isDeleted.eq(Boolean.FALSE);
    }
}
