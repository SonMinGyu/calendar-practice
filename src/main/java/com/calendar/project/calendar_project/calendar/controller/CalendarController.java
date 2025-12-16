package com.calendar.project.calendar_project.calendar.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.StringReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.component.VEvent;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/caldav/calendars")
@RequiredArgsConstructor
public class CalendarController {

    // method 분기처리
    @RequestMapping(value = {"/{userId}", "/{userId}/**"})
    public ResponseEntity<String> handleRequest(
            @PathVariable String userId,
            HttpServletRequest request,
            HttpServletResponse response,
            @RequestBody(required = false) String body
    ) throws IOException {
        String method = request.getMethod().toUpperCase();

        log.info("METHOD = " + method);
        log.info("USERID = " + userId);
        log.info("body = " + body);
        log.info("request = " + request.getRequestURI());

        if ("PROPFIND".equals(method)) {
            return handlePropFind(userId, request);
        } else if ("REPORT".equals(method)) {
            // 일정 조회
            return handleReport(request, body);
        } else if ("PUT".equals(method)) {
            // 일정 저장
            return (ResponseEntity) handlePut(userId, request, body);
        } else if("DELETE".equals(method)) {
            return handleDelete(request);
        } else if ("MKCALENDAR".equals(method)) {
            return handleMkCalendar(userId, request, body);
        }
        else {
            return ResponseEntity
                    .status(HttpStatus.METHOD_NOT_ALLOWED) // 405 Error
                    .build();
        }
    }

    private ResponseEntity<String> handlePropFind(String userId, HttpServletRequest request) {
        String requestUri = request.getRequestURI();


        String cleanUri = requestUri.endsWith("/") ? requestUri.substring(0, requestUri.length() - 1) : requestUri;
        String homeUri = "/" + userId;

        log.info("handlePropFind cleanUri = " + cleanUri);
        log.info("handlePropFind homeUri = " + homeUri);

        // 요청이 루트(Home)인지 확인
        if (cleanUri.equals(homeUri)) {
            log.info("handlePropFind HOME");
            return makeHomePropFindResponse(userId, homeUri);
        }
        // 요청이 개별 캘린더인지 확인 (예: /testuser/work)
        else {
            // DB 조회 필요
            log.info("handlePropFind Calendar");
            return makeCalendarPropFindResponse(userId, requestUri);
        }
    }

    private ResponseEntity<String> makeHomePropFindResponse(String userId, String requestUri) {
        StringBuilder xml = new StringBuilder();
        log.info("makeHomePropFindResponse requestUri =" + requestUri);
        xml.append("<?xml version=\"1.0\" encoding=\"utf-8\" ?>\n");
        xml.append("<D:multistatus xmlns:D=\"DAV:\" xmlns:C=\"urn:ietf:params:xml:ns:caldav\" xmlns:CS=\"http://calendarserver.org/ns/\">\n");

        xml.append("  <D:response>\n");
        xml.append("    <D:href>").append(requestUri).append("</D:href>\n");
        xml.append("    <D:propstat>\n");
        xml.append("      <D:prop>\n");

        // 1. 기본 정보
        xml.append("        <D:resourcetype><D:collection/></D:resourcetype>\n");
        xml.append("        <D:current-user-principal><D:href>/").append(userId).append("/</D:href></D:current-user-principal>\n");
        xml.append("        <C:calendar-home-set><D:href>/").append(userId).append("/</D:href></C:calendar-home-set>\n");

        // 권한 부여(없으면 Code=1010 발생)
        // 읽고(read), 쓰고(write), 자식생성(bind)이 가능
        xml.append("        <D:current-user-privilege-set>\n");
        xml.append("            <D:privilege><D:read/></D:privilege>\n");
        xml.append("            <D:privilege><D:write/></D:privilege>\n");
        xml.append("            <D:privilege><D:write-properties/></D:privilege>\n");
        xml.append("            <D:privilege><D:write-content/></D:privilege>\n");
        xml.append("            <D:privilege><D:bind/></D:privilege>\n"); // ★ bind가 있어야 MKCALENDAR 가능
        xml.append("            <D:privilege><D:unbind/></D:privilege>\n"); // ★ unbind가 있어야 DELETE 가능
        xml.append("        </D:current-user-privilege-set>\n");

        xml.append("      </D:prop>\n");
        xml.append("      <D:status>HTTP/1.1 200 OK</D:status>\n");
        xml.append("    </D:propstat>\n");
        xml.append("  </D:response>\n");

        // (선택) 여기에 자식 캘린더 목록을 Loop 돌며 추가하면 더 완벽함 (Depth: 1일 때)

        xml.append("</D:multistatus>");

        return ResponseEntity.status(207)
                .header("Content-Type", "application/xml; charset=UTF-8")
                .header("DAV", "1, 2, calendar-access") // 여기도 DAV 헤더 필수
                .body(xml.toString());
    }

    private ResponseEntity<String> makeCalendarPropFindResponse(String userId, String requestUri) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<D:multistatus xmlns:D=\"DAV:\" xmlns:C=\"urn:ietf:params:xml:ns:caldav\" xmlns:CS=\"http://calendarserver.org/ns/\" xmlns:IC=\"http://apple.com/ns/ical/\">\n");

        xml.append(" <D:response>\n");
        xml.append("  <D:href>").append(requestUri).append("</D:href>\n");
        xml.append("  <D:propstat>\n");
        xml.append("   <D:status>HTTP/1.1 200 OK</D:status>\n");
        xml.append("   <D:prop>\n");

        // 리소스 타입: 나는 '컬렉션'이자 '캘린더'이다.
        xml.append("    <D:resourcetype><D:collection/><C:calendar/></D:resourcetype>\n");

        // 캘린더 이름
        xml.append("    <D:displayname>내 업무 캘린더</D:displayname>\n");

        // 지원하는 엔티티 타입
        // 이 부분이 없거나 오타가 있으면 "entity type" 에러 발생
        xml.append("    <C:supported-calendar-component-set>\n");
        xml.append("     <C:comp name=\"VEVENT\"/>\n"); // 일정(Event) 지원
        xml.append("    </C:supported-calendar-component-set>\n");

        // 소유자
        xml.append("    <D:owner><D:href>/").append(userId).append("/</D:href></D:owner>\n");

        // 권한 (모든 권한 부여)
        xml.append("    <D:current-user-privilege-set>\n");
        xml.append("     <D:privilege><D:read/></D:privilege>\n");
        xml.append("     <D:privilege><D:write/></D:privilege>\n");
        xml.append("     <D:privilege><D:write-properties/></D:privilege>\n");
        xml.append("     <D:privilege><D:write-content/></D:privilege>\n");
        xml.append("     <D:privilege><D:bind/></D:privilege>\n");
        xml.append("     <D:privilege><D:unbind/></D:privilege>\n");
        xml.append("    </D:current-user-privilege-set>\n");

        // 버전 정보
        xml.append("    <CS:getctag>").append(System.currentTimeMillis()).append("</CS:getctag>\n");

        xml.append("   </D:prop>\n");
        xml.append("  </D:propstat>\n");
        xml.append(" </D:response>\n");
        xml.append("</D:multistatus>");

        return ResponseEntity.status(207)
                .header("Content-Type", "application/xml; charset=UTF-8")
                // ★ 중요: 이 헤더도 같이 줘야 확실합니다.
                .header("DAV", "1, 2, calendar-access")
                .body(xml.toString());
    }

    private ResponseEntity<String> handleMkCalendar(String userId, HttpServletRequest request, String body) {
        // URL에서 새로 만들 캘린더의 ID 추출
        String requestUri1 = request.getRequestURI();

        String requestUri = requestUri1.endsWith("/") ? requestUri1.substring(0, requestUri1.length() - 1) : requestUri1;
        String newCalendarPath = requestUri.substring(requestUri.lastIndexOf("/") + 1); // 단순히 마지막 부분만 딴 예시
        if (newCalendarPath.isEmpty()) {
            String temp = requestUri.substring(0, requestUri.length() - 1);
            newCalendarPath = temp.substring(temp.lastIndexOf("/") + 1);
        }

        // Body(XML)에서 displayname(화면에 보일 이름) 추출
        // 보통은 XML 파서(Jackson XML, DOM 등)를 사용
        String displayName = extractTagValue(body, "displayname");
        if (displayName == null || displayName.isEmpty()) {
            displayName = newCalendarPath; // 이름이 없으면 경로명을 이름으로 사용
        }

        String color = extractTagValue(body, "calendar-color");

        System.out.println(">>> 새 캘린더 생성 요청: ID=" + newCalendarPath + ", 이름=" + displayName + ", 색상=" + color);

        // DB에 저장하는 로직 추가
        // calendarRepository.save(new Calendar(userId, newCalendarPath, displayName, color));
        // saveToDatabase(userId, newCalendarPath, displayName);

        String scheme = request.getScheme(); // http
        String host = request.getHeader("Host"); // localhost:8080

        String locationUrl = scheme + "://" + host + requestUri;

        if (!locationUrl.endsWith("/")) {
            locationUrl += "/";
        }

        log.info(">>> MKCALENDAR Location: " + locationUrl);

        // 성공 응답 (201 Created)
        return ResponseEntity.status(HttpStatus.CREATED)
                .header("DAV", "1, 2, calendar-access")
                .header("Location", locationUrl)
                .header("Content-Length", "0")
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .header("Expires", "0")
                .build();
    }

    // 간단한 XML 태그 값 추출 헬퍼 메서드
    private String extractTagValue(String xml, String tagName) {
        if (xml == null) return null;
        // <D:displayname>내 업무</D:displayname> 또는 <displayname> 형태 찾기
        String pattern = ":?" + tagName + ">(.*?)</";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(xml);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    private ResponseEntity<Void> handlePut(String userId, HttpServletRequest request, String body) {
        log.info("PUT uri={}", request.getRequestURI());

        if (body == null || body.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(new StringReader(body));
            VEvent event = (VEvent) calendar.getComponent(Component.VEVENT);

            if (event == null || event.getUid() == null) {
                return ResponseEntity.badRequest().build();
            }

            String uidFromIcs = event.getUid().getValue();

            // DB 저장 로직 추가
            // eventService.save(userId, uidFromIcs, body);

            // ETag 생성 (DB 저장 후 버전/updatedAt 기반이면 더 좋음)
            String etag = Long.toString(System.currentTimeMillis());

            return ResponseEntity.noContent()
                    .header("ETag", "\"" + etag + "\"")
                    .header("Content-Length", "0")
                    .build();

        } catch (Exception e) {
            log.error("PUT parse/save failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    private ResponseEntity<String> handleReport(HttpServletRequest request, String body) {
        String xml = """
        <?xml version="1.0" encoding="utf-8" ?>
        <D:multistatus xmlns:D="DAV:" xmlns:C="urn:ietf:params:xml:ns:caldav">
        </D:multistatus>
        """;

        return ResponseEntity.status(207)
                .header("Content-Type", "application/xml; charset=UTF-8")
                .header("DAV", "1, 2, calendar-access")
                .body(xml);
    }

    public ResponseEntity<String> handleDelete(HttpServletRequest request) {
        String uri = request.getRequestURI();
        // 예: /caldav/user/event-123.ics -> event-123.ics 추출 로직 필요

        System.out.println("삭제 요청: " + uri);

        return ResponseEntity.ok().body(""); // 204 No Content
    }
}
