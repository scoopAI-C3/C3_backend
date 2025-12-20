package com.example.c3.domain.session.entity;

import com.example.c3.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sessions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Session extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false, unique = true, length = 36)
    private String sessionId;

    @Column(name = "client_ip", length = 45)
    private String clientIp;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    // 분석 결과 저장
    @Column(name = "style", length = 50)
    private String style;

    @Column(name = "style_description", columnDefinition = "TEXT")
    private String styleDescription;

    @Column(name = "decision_count")
    private Integer decisionCount;

    @Column(name = "ai_usage_frequency", length = 20)
    private String aiUsageFrequency;

    @Column(name = "avg_prompt_interval", length = 20)
    private String avgPromptInterval;

    @Column(name = "saved_time_minutes")
    private Integer savedTimeMinutes;

    @Column(name = "tradeoff", columnDefinition = "TEXT")
    private String tradeoff;

    @Column(name = "strengths", columnDefinition = "JSON")
    private String strengths;

    @Column(name = "cautions", columnDefinition = "JSON")
    private String cautions;

    @Column(name = "refinement_rate", length = 20)
    private String refinementRate;

    @Column(name = "decision_event_frequency", length = 20)
    private String decisionEventFrequency;

    @Column(name = "relative_styles", columnDefinition = "JSON")
    private String relativeStyles;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SessionEvent> events = new ArrayList<>();

    public void addEvent(SessionEvent event) {
        this.events.add(event);
        event.setSession(this);
    }

    public void updateAnalysisResult(String style, String styleDescription, Integer decisionCount,
                                     String aiUsageFrequency, String avgPromptInterval,
                                     Integer savedTimeMinutes, String tradeoff,
                                     String strengths, String cautions,
                                     String refinementRate, String decisionEventFrequency,
                                     String relativeStyles) {
        this.style = style;
        this.styleDescription = styleDescription;
        this.decisionCount = decisionCount;
        this.aiUsageFrequency = aiUsageFrequency;
        this.avgPromptInterval = avgPromptInterval;
        this.savedTimeMinutes = savedTimeMinutes;
        this.tradeoff = tradeoff;
        this.strengths = strengths;
        this.cautions = cautions;
        this.refinementRate = refinementRate;
        this.decisionEventFrequency = decisionEventFrequency;
        this.relativeStyles = relativeStyles;
        this.status = SessionStatus.ANALYZED;
        this.endedAt = LocalDateTime.now();
    }

    public void endSession() {
        this.status = SessionStatus.ENDED;
        this.endedAt = LocalDateTime.now();
    }
}
