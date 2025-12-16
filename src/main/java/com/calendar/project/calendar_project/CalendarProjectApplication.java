package com.calendar.project.calendar_project;

import com.calendar.project.calendar_project.user.domain.entity.User;
import com.calendar.project.calendar_project.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Slf4j
@SpringBootApplication
@EnableJpaAuditing
public class CalendarProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(CalendarProjectApplication.class, args);
	}

	@Bean // 스프링 시작할 때 실행됨
	public CommandLineRunner initData(UserRepository userRepository) {
		return args -> {
			if (userRepository.count() == 0) {
				User testUser = new User();
				testUser.setLoginId("testuser"); // 아이디
				testUser.setPassword("1234");     // 비번 (지금은 검증 안 하지만 저장해둠)
				userRepository.save(testUser);
				log.info(">>> 테스트용 유저 생성 완료: testuser");
			}
		};
	}
}
