package com.calendar.project.calendar_project.calendar.infrastructure;

import com.calendar.project.calendar_project.calendar.domain.entity.Calendar;

public interface CalendarRepositoryCustom {
    Calendar findCalendarByUserId(final Long userId);
}
