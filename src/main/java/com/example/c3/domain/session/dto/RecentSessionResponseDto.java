package com.example.c3.domain.session.dto;

import com.example.c3.domain.session.entity.SessionEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentSessionResponseDto {

    private String status;
    private List<RecentEventDto> events;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentEventDto {
        private String id;
        private String sessionId;
        private String type;
        private String startTime;
        private String endTime;
        private String summary;
    }

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static RecentSessionResponseDto from(List<SessionEvent> events) {
        List<RecentEventDto> eventDtos = events.stream()
                .map(e -> RecentEventDto.builder()
                        .id("evt_" + e.getId())
                        .sessionId(e.getSession() != null ? e.getSession().getSessionId() : null)
                        .type(e.getEventType())
                        .startTime(e.getRecordedAt() != null ? e.getRecordedAt().format(TIME_FORMATTER) : "")
                        .endTime(e.getRecordedAt() != null ? e.getRecordedAt().plusMinutes(5).format(TIME_FORMATTER) : "")
                        .summary(generateSummary(e))
                        .build())
                .collect(Collectors.toList());

        return RecentSessionResponseDto.builder()
                .status("ok")
                .events(eventDtos)
                .build();
    }

    private static String generateSummary(SessionEvent event) {
        Integer promptCount = event.getPromptCount();
        Integer refinementLoop = event.getRefinementLoop();
        Double avgInterval = event.getAvgPromptInterval();

        if (refinementLoop != null && refinementLoop >= 1) {
            return "수정·재질문 반복 → 사고 보조 중심";
        }
        if (promptCount != null && promptCount >= 3) {
            if (avgInterval != null && avgInterval < 10) {
                return "연속 질문 " + promptCount + "회 후 실행 결정을 AI에게 위임";
            }
            return "연속 질문 " + promptCount + "회 → 신중한 판단";
        }
        if ("DECISION_BOUNDARY".equals(event.getEventType())) {
            return "선택 기준을 묻는 질문 후 판단을 AI에게 위임";
        }
        if (promptCount != null && promptCount >= 2) {
            return "비교 요청 " + promptCount + "회 후 최종 선택을 AI에게 위임";
        }
        return "AI와 상호작용 진행";
    }
}
