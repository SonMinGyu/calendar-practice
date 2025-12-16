package com.calendar.project.calendar_project.calendar.domain.entity;

import com.calendar.project.calendar_project.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import java.time.ZonedDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "EVENTS")
public class Event extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long calendarId;

    // 이벤트
    @Column(unique = true, nullable = false)
    private String icsId;

    @Column(nullable = false)
    private String eTag;

    @Column(columnDefinition = "TIMESTAMP")
    private ZonedDateTime startAt;

    @Column(columnDefinition = "TIMESTAMP")
    private ZonedDateTime endAt;

    @Lob
    private String rawIcs;
}
