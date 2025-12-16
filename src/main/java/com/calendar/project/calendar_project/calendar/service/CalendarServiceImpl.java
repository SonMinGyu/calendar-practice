package com.calendar.project.calendar_project.calendar.service;

import com.calendar.project.calendar_project.calendar.domain.entity.Calendar;
import com.calendar.project.calendar_project.calendar.repository.CalendarRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CalendarServiceImpl implements CalendarService {

    private final CalendarRepository calendarRepository;

    @Transactional
    @Override
    public Calendar getOrCreateDefaultCalendar(final Long userId) {
        Calendar calendar = findCalendarByUserId(userId);

        if (calendar != null) {
            return calendar;
        }

        return calendarRepository.save(
                Calendar.builder()
                        .userId(userId)
                        .calendarName(userId + "'s calendar")
                        .cTag(UUID.randomUUID().toString())
                        .build());
    }

    // 함수 사용시 null 처리 필요
    @Override
    public Calendar findCalendarByUserId(final Long userId) {
        return calendarRepository.findCalendarByUserId(userId);
    }
}
