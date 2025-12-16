package com.calendar.project.calendar_project.config.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class CalDavHeaderFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // 1. CalDAV 필수 헤더: "나는 CalDAV 서버다!"라고 신분 증명
        res.setHeader("DAV", "1, 2, calendar-access");

        // 2. 허용 메서드 목록 (WebDAV 메서드 포함)
        res.setHeader("Allow", "OPTIONS, GET, HEAD, POST, PUT, DELETE, TRACE, COPY, MOVE, PROPFIND, PROPPATCH, REPORT, MKCALENDAR");

        // 4. Spring의 기본 OPTIONS 처리기가 가로챘을 때를 대비해,
        //    OPTIONS 요청이면 우리가 200 OK를 주고 끝내버립니다. (컨트롤러까지 안 가도 됨)
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            res.setStatus(HttpServletResponse.SC_OK);
            return; // 여기서 응답 종료!
        }

        // 다른 요청(PROPFIND 등)은 컨트롤러로 통과시킴
        chain.doFilter(request, response);
    }
}
