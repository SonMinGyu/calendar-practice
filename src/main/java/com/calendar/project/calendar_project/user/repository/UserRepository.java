package com.calendar.project.calendar_project.user.repository;

import com.calendar.project.calendar_project.user.domain.entity.User;
import com.calendar.project.calendar_project.user.infrastructure.UserRepositoryCustom;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long>, UserRepositoryCustom {
}
