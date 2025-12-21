package com.example.c3.domain.session.dto;

import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import lombok.extern.slf4j.Slf4j;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultResponseDto {

    private String sessionId;
    private PrimaryStyleDto primaryStyle;
    private StyleDetailDto styleDetail;  // 스타일 상세 정보 추가
    private DataSummaryDto dataSummary;
    private List<String> strengths;
    private List<String> cautions;
    private DailyTimelineDto dailyTimeline;
    private Map<String, Double> roleDistribution;
    private Map<String, Double> relativeStyles;
    private Map<String, Double> aiToolUsage;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrimaryStyleDto {
        private String typeCode;
        private String displayName;
        private String description;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DataSummaryDto {
        private String aiUsageFrequency;
        private String avgPromptInterval;
        private String refinementRate;
        private String decisionEventFrequency;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyTimelineDto {
        private Integer decisionCount;
        private List<TimelineEventDto> events;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimelineEventDto {
        private String start;
        private String end;
        private String label;
    }

    /**
     * 스타일 상세 정보 DTO
     * DB의 ai_collaboration_type_content 테이블에서 조회
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StyleDetailDto {
        private String tagline;           // "AI를 실행 파트너로 사용하는 타입"
        private String summary;           // 설명 요약
        private String todayMessage;      // 오늘 하루 멘트
        private String description;       // 상세 설명
        private String catchphrase;       // 한줄 캐치프레이즈
        private List<String> detailStrengths;  // 상세 강점 목록
        private List<String> detailCautions;   // 상세 주의사항 목록
        private String tip;               // 팁/조언
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Session과 스타일 콘텐츠 Map으로부터 ResultResponseDto 생성
     */
    public static ResultResponseDto from(Session session, Map<String, String> styleContentMap) {
        return from(session, styleContentMap, "ko");
    }

    /**
     * Session과 스타일 콘텐츠 Map, 언어로부터 ResultResponseDto 생성
     * @param language "ko" 또는 "en"
     */
    public static ResultResponseDto from(Session session, Map<String, String> styleContentMap, String language) {
        boolean isEnglish = "en".equalsIgnoreCase(language);
        ResultResponseDto dto = from(session, isEnglish);

        // styleDetail 설정
        if (styleContentMap != null && !styleContentMap.isEmpty()) {
            List<String> detailStrengths = new ArrayList<>();
            List<String> detailCautions = new ArrayList<>();

            // strength_1, strength_2, strength_3 추출
            for (int i = 1; i <= 5; i++) {
                String strength = styleContentMap.get("strength_" + i);
                if (strength != null) detailStrengths.add(strength);
                String caution = styleContentMap.get("caution_" + i);
                if (caution != null) detailCautions.add(caution);
            }

            StyleDetailDto styleDetail = StyleDetailDto.builder()
                    .tagline(styleContentMap.get("tagline"))
                    .summary(styleContentMap.get("summary"))
                    .todayMessage(styleContentMap.get("today_message"))
                    .description(styleContentMap.get("description"))
                    .catchphrase(styleContentMap.get("catchphrase"))
                    .detailStrengths(detailStrengths)
                    .detailCautions(detailCautions)
                    .tip(styleContentMap.get("tip"))
                    .build();

            return ResultResponseDto.builder()
                    .sessionId(dto.getSessionId())
                    .primaryStyle(dto.getPrimaryStyle())
                    .styleDetail(styleDetail)
                    .dataSummary(dto.getDataSummary())
                    .strengths(dto.getStrengths())
                    .cautions(dto.getCautions())
                    .dailyTimeline(dto.getDailyTimeline())
                    .roleDistribution(dto.getRoleDistribution())
                    .relativeStyles(dto.getRelativeStyles())
                    .aiToolUsage(dto.getAiToolUsage())
                    .build();
        }

        return dto;
    }

    public static ResultResponseDto from(Session session) {
        return from(session, false);
    }

    public static ResultResponseDto from(Session session, boolean isEnglish) {
        List<SessionEvent> events = session.getEvents();

        // Timeline events 추출
        List<TimelineEventDto> timelineEvents = events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()) ||
                        "RAPID_INTERACTION".equals(e.getEventType()) ||
                        "REFINEMENT_LOOP".equals(e.getEventType()))
                .map(e -> TimelineEventDto.builder()
                        .start(e.getRecordedAt() != null ? e.getRecordedAt().format(TIME_FORMATTER) : "")
                        .end(e.getRecordedAt() != null ? e.getRecordedAt().plusMinutes(5).format(TIME_FORMATTER) : "")
                        .label(generateEventLabel(e, isEnglish))
                        .build())
                .collect(Collectors.toList());

        int decisionCount = session.getDecisionCount() != null ? session.getDecisionCount() : timelineEvents.size();

        // relative styles 파싱 (AI 분석 결과)
        log.debug("Session relativeStyles raw: {}", session.getRelativeStyles());
        Map<String, Double> relativeStylesMap = parseJsonToMap(session.getRelativeStyles());
        log.debug("Parsed relativeStylesMap: {}", relativeStylesMap);

        // Role distribution 계산 (이벤트 데이터 기반) - 추후 사용 예정
        // Map<String, Double> roleDistributionMap = calculateRoleDistribution(events);
        // log.debug("Calculated roleDistribution: {}", roleDistributionMap);

        // AI tool usage 계산 (프론트에서 전송한 domain 기반)
        Map<String, Double> aiToolUsageMap = calculateAiToolUsage(events);
        log.debug("Calculated aiToolUsage: {}", aiToolUsageMap);

        // AI 분석 결과에서 strengths, cautions 가져오기
        List<String> strengths = parseJsonToList(session.getStrengths());
        List<String> cautions = parseJsonToList(session.getCautions());

        // AI 분석 결과에서 refinementRate, decisionEventFrequency 가져오기
        String refinementRate = session.getRefinementRate() != null ? session.getRefinementRate() : "medium";
        String decisionEventFrequency = session.getDecisionEventFrequency() != null ? session.getDecisionEventFrequency() : "medium";

        return ResultResponseDto.builder()
                .sessionId(session.getSessionId())
                .primaryStyle(PrimaryStyleDto.builder()
                        .typeCode(convertToTypeCode(session.getStyle()))
                        .displayName(session.getStyle())
                        .description(session.getStyleDescription())
                        .build())
                .dataSummary(DataSummaryDto.builder()
                        .aiUsageFrequency(session.getAiUsageFrequency())
                        .avgPromptInterval(session.getAvgPromptInterval())
                        .refinementRate(refinementRate)
                        .decisionEventFrequency(decisionEventFrequency)
                        .build())
                .strengths(strengths)
                .cautions(cautions)
                .dailyTimeline(DailyTimelineDto.builder()
                        .decisionCount(decisionCount)
                        .events(timelineEvents)
                        .build())
                .roleDistribution(null)  // 추후 사용 예정
                .relativeStyles(relativeStylesMap)
                .aiToolUsage(aiToolUsageMap)
                .build();
    }

    private static String convertToTypeCode(String style) {
        if (style == null) return "BALANCED_COLLABORATOR";
        return style.toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");
    }

    private static List<String> getStrengthsForStyle(String style) {
        if (style == null) return List.of("균형 잡힌 협업", "다양한 상황 대응");

        return switch (style) {
            case "AI-Driven Executor" -> List.of("해커톤 / 프로토타이핑", "빠른 아이디어 검증");
            case "AI-Assisted Thinker" -> List.of("깊이 있는 분석", "신중한 의사결정");
            case "AI Checker" -> List.of("정확성 검증", "품질 관리");
            case "Balanced Collaborator" -> List.of("균형 잡힌 협업", "상황별 유연한 대응");
            default -> List.of("AI 활용 최적화", "효율적 협업");
        };
    }

    private static List<String> getCautionsForStyle(String style) {
        if (style == null) return List.of("극단적 상황", "시간 압박");

        return switch (style) {
            case "AI-Driven Executor" -> List.of("중요한 의사결정", "장기 전략 수립");
            case "AI-Assisted Thinker" -> List.of("빠른 결정 필요 시", "단순 반복 작업");
            case "AI Checker" -> List.of("창의적 작업", "새로운 아이디어 탐색");
            case "Balanced Collaborator" -> List.of("극단적 시간 압박", "매우 단순한 작업");
            default -> List.of("주의 필요 상황", "재검토 권장");
        };
    }

    private static String calculateRefinementRate(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) return "medium";

        long refinementCount = events.stream()
                .filter(e -> e.getRefinementLoop() != null && e.getRefinementLoop() >= 1)
                .count();

        double rate = (double) refinementCount / events.size();
        if (rate >= 0.5) return "high";
        if (rate >= 0.2) return "medium";
        return "low";
    }

    private static String calculateDecisionEventFrequency(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) return "medium";

        long decisionCount = events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()))
                .count();

        double rate = (double) decisionCount / events.size();
        if (rate >= 0.5) return "high";
        if (rate >= 0.2) return "medium";
        return "low";
    }

    private static String generateEventLabel(SessionEvent event, boolean isEnglish) {
        Integer promptCount = event.getPromptCount();
        Double avgInterval = event.getAvgPromptInterval();
        Integer refinementLoop = event.getRefinementLoop();

        if (refinementLoop != null && refinementLoop >= 1) {
            return isEnglish ? "Refinement loop → Thinking assistance" : "수정·재질문 반복 → 사고 보조 중심";
        }
        if (promptCount != null && promptCount >= 3) {
            if (avgInterval != null && avgInterval < 10) {
                return isEnglish ? "Consecutive questions → Execution delegation" : "연속 질문 후 실행 위임";
            }
            return isEnglish
                    ? "Consecutive " + promptCount + " questions → Careful judgment"
                    : "연속 질문 " + promptCount + "회 → 신중한 판단";
        }
        if ("DECISION_BOUNDARY".equals(event.getEventType())) {
            return isEnglish ? "Decision request" : "선택 판단 요청";
        }
        return isEnglish ? "AI interaction" : "AI와 상호작용";
    }

    /**
     * AI 역할 분포 계산
     * - decision: 의사결정 관련 이벤트 (DECISION_BOUNDARY, INTERACTION_SUMMARY)
     * - thinking: 사고 보조 (refinementLoop >= 1 이면서 decision이 아닌 것)
     * - execution: 실행 위임 (빠른 상호작용, avgPromptInterval < 10초)
     * - information: 정보 검색 (위 카테고리에 해당하지 않는 일반 질의)
     *
     * 각 이벤트는 하나의 카테고리에만 속함 (우선순위: decision > thinking > execution > information)
     */
    private static Map<String, Double> calculateRoleDistribution(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) {
            return Collections.emptyMap();
        }

        long decisionCount = 0;
        long thinkingCount = 0;
        long executionCount = 0;
        long informationCount = 0;

        for (SessionEvent e : events) {
            // 우선순위에 따라 하나의 카테고리에만 분류
            if ("DECISION_BOUNDARY".equals(e.getEventType()) || "INTERACTION_SUMMARY".equals(e.getEventType())) {
                decisionCount++;
            } else if (e.getRefinementLoop() != null && e.getRefinementLoop() >= 1) {
                thinkingCount++;
            } else if (e.getAvgPromptInterval() != null && e.getAvgPromptInterval() < 10) {
                executionCount++;
            } else {
                informationCount++;
            }
        }

        long total = decisionCount + thinkingCount + executionCount + informationCount;
        if (total == 0) {
            return Collections.emptyMap();
        }

        Map<String, Double> result = new LinkedHashMap<>();
        result.put("information", Math.round((double) informationCount / total * 100) / 100.0);
        result.put("thinking", Math.round((double) thinkingCount / total * 100) / 100.0);
        result.put("execution", Math.round((double) executionCount / total * 100) / 100.0);
        result.put("decision", Math.round((double) decisionCount / total * 100) / 100.0);
        return result;
    }

    private static final Set<String> KNOWN_AI_TOOLS = Set.of(
            "chatgpt", "claude", "gemini", "copilot", "perplexity", "midjourney", "cursor", "notion"
    );

    private static Map<String, Double> calculateAiToolUsage(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Long> domainCounts = events.stream()
                .filter(e -> e.getDomain() != null && !e.getDomain().isEmpty())
                .map(e -> normalizeDomain(e.getDomain()))
                .filter(domain -> domain != null && KNOWN_AI_TOOLS.contains(domain))
                .collect(Collectors.groupingBy(
                        domain -> domain,
                        Collectors.counting()
                ));

        if (domainCounts.isEmpty()) {
            return Collections.emptyMap();
        }

        long total = domainCounts.values().stream().mapToLong(Long::longValue).sum();

        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, Long> entry : domainCounts.entrySet()) {
            result.put(entry.getKey(), Math.round((double) entry.getValue() / total * 100) / 100.0);
        }
        return result;
    }

    private static String normalizeDomain(String domain) {
        if (domain == null || domain.isEmpty()) return null;
        String lowerDomain = domain.toLowerCase().trim();

        // 알려진 AI 도구 도메인 매핑
        if (lowerDomain.contains("openai") || lowerDomain.contains("chatgpt")) return "chatgpt";
        if (lowerDomain.contains("claude") || lowerDomain.contains("anthropic")) return "claude";
        if (lowerDomain.contains("gemini") || lowerDomain.contains("google") || lowerDomain.contains("bard")) return "gemini";
        if (lowerDomain.contains("copilot") || lowerDomain.contains("github")) return "copilot";
        if (lowerDomain.contains("perplexity")) return "perplexity";
        if (lowerDomain.contains("midjourney")) return "midjourney";
        if (lowerDomain.contains("cursor")) return "cursor";
        if (lowerDomain.contains("notion")) return "notion";

        // URL 형식인 경우 도메인 추출 시도
        if (lowerDomain.contains(".")) {
            String[] parts = lowerDomain.replace("https://", "").replace("http://", "").split("/")[0].split("\\.");
            if (parts.length >= 2) {
                String extracted = parts[parts.length - 2];
                if (KNOWN_AI_TOOLS.contains(extracted)) {
                    return extracted;
                }
            }
        }

        // 알려지지 않은 도메인은 null 반환 (필터링됨)
        return null;
    }

    private static Map<String, Double> parseJsonToMap(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Double> result = OBJECT_MAPPER.readValue(json, new TypeReference<Map<String, Double>>() {});
            return result != null ? result : Collections.emptyMap();
        } catch (Exception e) {
            // JSON 파싱 실패 시 빈 맵 반환
            return Collections.emptyMap();
        }
    }

    private static List<String> parseJsonToList(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyList();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
