package com.calendar.project.calendar_project.calendar.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/caldav")
public class CalDavRootController {

    @RequestMapping("/")
    public ResponseEntity<String> handleRoot(
            HttpServletRequest request
    ) {
        String method = request.getMethod();
        log.info("CalDAV ROOT: {} {}", method, request.getRequestURI());

        if (!"PROPFIND".equalsIgnoreCase(method)) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body("");
        }

        // 여기서는 인증된 사용자 이름을 principal로 사용
        String userId = "testuser";
        String principalHref = "/caldav/principals/" + userId + "/";

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        sb.append("<D:multistatus xmlns:D=\"DAV:\" xmlns:C=\"urn:ietf:params:xml:ns:caldav\">\n");
        sb.append("  <D:response>\n");
        sb.append("    <D:href>/caldav/</D:href>\n");
        sb.append("    <D:propstat>\n");
        sb.append("      <D:prop>\n");
        sb.append("        <D:current-user-principal>\n");
        sb.append("          <D:href>").append(principalHref).append("</D:href>\n");
        sb.append("        </D:current-user-principal>\n");
        sb.append("      </D:prop>\n");
        sb.append("      <D:status>HTTP/1.1 200 OK</D:status>\n");
        sb.append("    </D:propstat>\n");
        sb.append("  </D:response>\n");
        sb.append("</D:multistatus>\n");

        return ResponseEntity.status(207)
                .header("Content-Type", "application/xml; charset=UTF-8")
                .header("DAV", "1, 2, calendar-access")
                .body(sb.toString());
    }
}
