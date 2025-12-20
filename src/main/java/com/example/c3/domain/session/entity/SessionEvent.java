package com.example.c3.domain.session.entity;

import com.example.c3.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "session_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class SessionEvent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", referencedColumnName = "session_id")
    @Setter
    private Session session;

    @Column(name = "event_type", nullable = false, length = 50)
    private String eventType;

    @Column(name = "domain", length = 100)
    private String domain;

    @Column(name = "prompt_count")
    private Integer promptCount;

    @Column(name = "avg_prompt_interval")
    private Double avgPromptInterval;

    @Column(name = "avg_prompt_length")
    private Double avgPromptLength;

    @Column(name = "refinement_loop")
    private Integer refinementLoop;

    @Column(name = "event_timestamp")
    private Long eventTimestamp;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    @Column(name = "agent_state", length = 30)
    private String agentState;

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }
}
