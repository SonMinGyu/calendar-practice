package com.calendar.project.calendar_project.calendar.repository;

import com.calendar.project.calendar_project.calendar.domain.entity.Event;
import com.calendar.project.calendar_project.calendar.infrastructure.EventRepositoryCustom;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long>, EventRepositoryCustom {

}
