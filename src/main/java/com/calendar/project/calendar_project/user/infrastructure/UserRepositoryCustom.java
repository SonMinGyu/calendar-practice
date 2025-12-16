package com.calendar.project.calendar_project.user.infrastructure;

import com.calendar.project.calendar_project.user.domain.entity.User;

public interface UserRepositoryCustom {
    User findUserByUserId(final String loginId);
}
