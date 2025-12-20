package com.example.c3.domain.session.dto;

import com.example.c3.domain.session.entity.Session;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.format.DateTimeFormatter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecentSessionResponseDto {

    private String sessionId;
    private String date;
    private String style;

    public static RecentSessionResponseDto from(Session session) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String dateStr = session.getEndedAt() != null
                ? session.getEndedAt().format(formatter)
                : session.getCreatedAt().format(formatter);

        return RecentSessionResponseDto.builder()
                .sessionId(session.getSessionId())
                .date(dateStr)
                .style(session.getStyle())
                .build();
    }
}
