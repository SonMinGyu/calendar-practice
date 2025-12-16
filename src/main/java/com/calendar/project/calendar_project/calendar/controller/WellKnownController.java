package com.calendar.project.calendar_project.calendar.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class WellKnownController {

    @RequestMapping("/.well-known/caldav")
    public ResponseEntity<Void> wellKnownCalDav(HttpServletRequest request) {
        String method = request.getMethod();
        log.info("/.well-known/caldav 접근");
        return ResponseEntity
                .status(HttpStatus.TEMPORARY_REDIRECT)
                .location(URI.create("/caldav/"))
                .build();
    }

    // 2. [추가] macOS가 찔러보는 모든 엉뚱한 경로들을 다 잡아서 리다이렉트
    @RequestMapping(value = {
            "/"                    // 루트
    })
    public ResponseEntity<Void> catchAllDiscovery(HttpServletRequest request) {
        log.info(">>> macOS의 경로 탐색 발견: " + request.getRequestURI() + " -> 리다이렉트");
        return redirect("/caldav/");
    }

    // 리다이렉트 헬퍼 메서드
    private ResponseEntity<Void> redirect(String location) {
        return ResponseEntity
                .status(HttpStatus.TEMPORARY_REDIRECT) // 307
                .location(URI.create(location))
                .build();
    }
}
