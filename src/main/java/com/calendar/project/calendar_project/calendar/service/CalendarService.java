package com.calendar.project.calendar_project.calendar.service;

import com.calendar.project.calendar_project.calendar.domain.entity.Calendar;

public interface CalendarService {
    Calendar getOrCreateDefaultCalendar(final Long userId);
    Calendar findCalendarByUserId(final Long userId);
}
