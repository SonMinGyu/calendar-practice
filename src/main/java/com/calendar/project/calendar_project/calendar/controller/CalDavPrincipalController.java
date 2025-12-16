package com.calendar.project.calendar_project.calendar.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/caldav/principals")
public class CalDavPrincipalController {

    @RequestMapping("/{userId}/")
    public ResponseEntity<String> handlePrincipal(
            @PathVariable String userId,
            HttpServletRequest request
    ) {
        String method = request.getMethod();
        log.info("PRINCIPAL: {} {}", method, request.getRequestURI());

        if (!"PROPFIND".equalsIgnoreCase(method)) {
            return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body("");
        }

        String principalHref = "/caldav/principals/" + userId + "/";
        String calendarHomeHref = "/caldav/calendars/" + userId + "/";

        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        xml.append("<D:multistatus xmlns:D=\"DAV:\" xmlns:C=\"urn:ietf:params:xml:ns:caldav\">\n");
        xml.append("  <D:response>\n");
        xml.append("    <D:href>").append(principalHref).append("</D:href>\n");
        xml.append("    <D:propstat>\n");
        xml.append("      <D:prop>\n");

        // 이 리소스는 principal이다
        xml.append("        <D:resourcetype><D:principal/></D:resourcetype>\n");

        // 사용자의 표시 이름
        xml.append("        <D:displayname>").append(escapeXml(userId)).append("</D:displayname>\n");

        // ★ 이 유저의 calendar-home-set 이 어디인지
        xml.append("        <C:calendar-home-set>\n");
        xml.append("          <D:href>").append(calendarHomeHref).append("</D:href>\n");
        xml.append("        </C:calendar-home-set>\n");

        xml.append("      </D:prop>\n");
        xml.append("      <D:status>HTTP/1.1 200 OK</D:status>\n");
        xml.append("    </D:propstat>\n");
        xml.append("  </D:response>\n");
        xml.append("</D:multistatus>\n");

        return ResponseEntity.status(207)
                .header("Content-Type", "application/xml; charset=UTF-8")
                .header("DAV", "1, 2, calendar-access")
                .body(xml.toString());
    }

    private String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}

