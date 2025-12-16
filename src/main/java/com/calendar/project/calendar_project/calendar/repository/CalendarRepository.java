package com.calendar.project.calendar_project.calendar.repository;

import com.calendar.project.calendar_project.calendar.domain.entity.Calendar;
import com.calendar.project.calendar_project.calendar.infrastructure.CalendarRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendarRepository extends JpaRepository<Calendar, Long>, CalendarRepositoryCustom {
}
