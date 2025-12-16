package com.calendar.project.calendar_project.user.service;

import com.calendar.project.calendar_project.user.domain.entity.User;
import com.calendar.project.calendar_project.user.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public Long getUserId(final String loginId, final String password) {
        User user = userRepository.findUserByUserId(loginId);

        if (user == null) {
            throw new RuntimeException("존재하지 않는 유저입니다.");
        }

        // 해시값으로 변경하여 저장했으면 해시값 비교 필요
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("올바르지 않은 비밀번호 입니다.");
        }

        return user.getId();
    }
}
