"""
Collaboration Analysis Graph
SpoonOS Graph + Agent 패턴을 활용한 AI 협업 스타일 분석 그래프

해커톤 보너스 요건: Graph 기술 활용 (Graph + Agent)

Graph 구조:
    START
      │
      ▼
    [extract_metrics]  ──── 메트릭 추출
      │
      ▼
    [analyze_patterns] ──── 패턴 분석 (병렬 가능)
      │
      ├── prompt_pattern_analyzer
      ├── interval_pattern_analyzer
      └── refinement_pattern_analyzer
      │
      ▼
    [behavior_scoring]  ──── 행동 점수화
      │
      ▼
    [llm_analysis]      ──── LLM 기반 심층 분석
      │
      ▼
    [determine_style]   ──── 스타일 결정
      │
      ▼
    [generate_report]   ──── 최종 리포트 생성
      │
      ▼
     END
"""

import asyncio
import time
from typing import Any, Callable, Optional
from dataclasses import dataclass

from .state import CollaborationState, NodeResult, COLLABORATION_STYLES, get_collaboration_styles

# SpoonOS Graph imports (with fallback)
try:
    from spoon_ai.graph import (
        StateGraph,
        START,
        END,
        node_decorator,
        router_decorator,
    )
    from spoon_ai import SpoonAgent
    from spoon_ai.llm import LLMConfig
    SPOON_GRAPH_AVAILABLE = True
except ImportError:
    SPOON_GRAPH_AVAILABLE = False
    START = "START"
    END = "END"


class CollaborationAnalysisGraph:
    """
    Graph 기반 AI 협업 스타일 분석기

    SpoonOS의 StateGraph를 활용하여 다단계 분석 파이프라인 구성
    """

    def __init__(self, llm_config: Optional[dict] = None):
        """
        Args:
            llm_config: LLM 설정 (provider, model, temperature 등)
        """
        self.llm_config = llm_config or {
            "provider": "openai",
            "model": "gpt-4o-mini",
            "temperature": 0.7
        }
        self.graph = self._build_graph()

    def _build_graph(self):
        """Graph 구조 정의"""
        if SPOON_GRAPH_AVAILABLE:
            return self._build_spoon_graph()
        else:
            return self._build_fallback_graph()

    def _build_spoon_graph(self):
        """SpoonOS StateGraph 사용"""
        graph = StateGraph(CollaborationState)

        # 노드 추가
        graph.add_node("extract_metrics", self._node_extract_metrics)
        graph.add_node("analyze_patterns", self._node_analyze_patterns)
        graph.add_node("behavior_scoring", self._node_behavior_scoring)
        graph.add_node("llm_analysis", self._node_llm_analysis)
        graph.add_node("determine_style", self._node_determine_style)
        graph.add_node("generate_report", self._node_generate_report)

        # 엣지 정의 (순차 실행)
        graph.add_edge(START, "extract_metrics")
        graph.add_edge("extract_metrics", "analyze_patterns")
        graph.add_edge("analyze_patterns", "behavior_scoring")
        graph.add_edge("behavior_scoring", "llm_analysis")
        graph.add_edge("llm_analysis", "determine_style")
        graph.add_edge("determine_style", "generate_report")
        graph.add_edge("generate_report", END)

        return graph.compile()

    def _build_fallback_graph(self):
        """SpoonOS 미설치 시 폴백 그래프"""
        return None

    # ================================
    # Graph Nodes
    # ================================

    async def _node_extract_metrics(self, state: CollaborationState) -> CollaborationState:
        """
        Node 1: 메트릭 추출
        세션 이벤트에서 핵심 메트릭을 추출
        """
        events = state.get("events", [])

        total_prompts = sum(e.get("promptCount", 0) or 0 for e in events)

        intervals = [e.get("avgPromptInterval") for e in events if e.get("avgPromptInterval")]
        avg_interval = sum(intervals) / len(intervals) if intervals else 0.0

        refinement_loops = sum(e.get("refinementLoop", 0) or 0 for e in events)

        decision_boundaries = sum(
            1 for e in events if e.get("eventType") == "DECISION_BOUNDARY"
        )

        prompt_lengths = [e.get("avgPromptLength") for e in events if e.get("avgPromptLength")]
        avg_prompt_length = sum(prompt_lengths) / len(prompt_lengths) if prompt_lengths else 0.0

        # 이벤트 타입별 분포
        event_type_counts = {}
        for e in events:
            et = e.get("eventType") or "UNKNOWN"  # None도 "UNKNOWN"으로 처리
            event_type_counts[et] = event_type_counts.get(et, 0) + 1

        state["metrics"] = {
            "total_prompts": total_prompts,
            "avg_interval": round(avg_interval, 2),
            "refinement_loops": refinement_loops,
            "decision_boundaries": decision_boundaries,
            "avg_prompt_length": round(avg_prompt_length, 2),
            "event_count": len(events),
            "event_type_distribution": event_type_counts
        }

        state["nodes_executed"] = state.get("nodes_executed", []) + ["extract_metrics"]
        return state

    async def _node_analyze_patterns(self, state: CollaborationState) -> CollaborationState:
        """
        Node 2: 패턴 분석
        추출된 메트릭에서 행동 패턴을 분석 (병렬 처리 가능)
        """
        metrics = state.get("metrics", {})
        language = state.get("language", "ko")
        is_english = language.lower() == "en"

        # 병렬로 3가지 패턴 분석
        patterns = await asyncio.gather(
            self._analyze_prompt_pattern(metrics, is_english),
            self._analyze_interval_pattern(metrics, is_english),
            self._analyze_refinement_pattern(metrics, is_english)
        )

        prompt_pattern, interval_pattern, refinement_pattern = patterns

        state["patterns"] = {
            "prompt": prompt_pattern,
            "interval": interval_pattern,
            "refinement": refinement_pattern
        }

        # 패턴 인사이트 생성
        insights = []
        if prompt_pattern["level"] == "high":
            insights.append("High AI usage frequency: Active AI dependency pattern" if is_english else "높은 AI 활용 빈도: 적극적인 AI 의존 패턴")
        elif prompt_pattern["level"] == "low":
            insights.append("Low AI usage frequency: Selective AI utilization pattern" if is_english else "낮은 AI 활용 빈도: 선택적 AI 활용 패턴")

        if interval_pattern["level"] == "short":
            insights.append("Rapid interaction: Execution-focused quick decision-making" if is_english else "빠른 상호작용: 실행 중심의 빠른 의사결정")
        elif interval_pattern["level"] == "long":
            insights.append("Careful interaction: AI utilization after deep thinking" if is_english else "신중한 상호작용: 깊은 사고 후 AI 활용")

        if refinement_pattern["level"] == "high":
            insights.append("Iterative refinement: Collaborative thinking process with AI" if is_english else "반복적 수정: AI와의 협력적 사고 과정")

        state["pattern_insights"] = insights
        state["nodes_executed"] = state.get("nodes_executed", []) + ["analyze_patterns"]
        return state

    async def _analyze_prompt_pattern(self, metrics: dict, is_english: bool = False) -> dict:
        """프롬프트 패턴 분석"""
        total = metrics.get("total_prompts", 0)
        if total > 50:
            return {"level": "high", "score": 0.9, "description": "Very active AI utilization" if is_english else "매우 적극적인 AI 활용"}
        elif total > 20:
            return {"level": "medium", "score": 0.5, "description": "Appropriate AI utilization" if is_english else "적절한 AI 활용"}
        else:
            return {"level": "low", "score": 0.2, "description": "Selective AI utilization" if is_english else "선택적 AI 활용"}

    async def _analyze_interval_pattern(self, metrics: dict, is_english: bool = False) -> dict:
        """인터벌 패턴 분석"""
        interval = metrics.get("avg_interval", 10)
        if interval < 5:
            return {"level": "short", "score": 0.9, "description": "Rapid consecutive interactions" if is_english else "빠른 연속 상호작용"}
        elif interval < 30:
            return {"level": "medium", "score": 0.5, "description": "Moderate thinking time" if is_english else "적당한 사고 시간"}
        else:
            return {"level": "long", "score": 0.2, "description": "Interaction after sufficient thinking" if is_english else "충분한 사고 후 상호작용"}

    async def _analyze_refinement_pattern(self, metrics: dict, is_english: bool = False) -> dict:
        """수정 패턴 분석"""
        loops = metrics.get("refinement_loops", 0)
        total = metrics.get("total_prompts", 1)
        rate = loops / max(total, 1)

        if rate > 0.3:
            return {"level": "high", "score": 0.8, "description": "Active iterative refinement" if is_english else "적극적인 반복 수정"}
        elif rate > 0.1:
            return {"level": "medium", "score": 0.5, "description": "Moderate refinement process" if is_english else "적당한 수정 과정"}
        else:
            return {"level": "low", "score": 0.2, "description": "Acceptance without modification" if is_english else "수정 없이 수용"}

    async def _node_behavior_scoring(self, state: CollaborationState) -> CollaborationState:
        """
        Node 3: 행동 점수화
        패턴을 기반으로 각 스타일에 대한 점수 계산
        """
        patterns = state.get("patterns", {})
        prompt_pattern = patterns.get("prompt", {})
        interval_pattern = patterns.get("interval", {})
        refinement_pattern = patterns.get("refinement", {})

        scores = {
            "AI-Driven Executor": 0.0,
            "AI-Assisted Thinker": 0.0,
            "AI Checker": 0.0,
            "Balanced Collaborator": 0.0
        }

        # AI-Driven Executor: 높은 프롬프트 + 짧은 인터벌 + 낮은 수정
        if prompt_pattern.get("level") == "high":
            scores["AI-Driven Executor"] += 0.35
        if interval_pattern.get("level") == "short":
            scores["AI-Driven Executor"] += 0.35
        if refinement_pattern.get("level") == "low":
            scores["AI-Driven Executor"] += 0.2

        # AI-Assisted Thinker: 중간 프롬프트 + 긴 인터벌 + 높은 수정
        if prompt_pattern.get("level") == "medium":
            scores["AI-Assisted Thinker"] += 0.25
        if interval_pattern.get("level") == "long":
            scores["AI-Assisted Thinker"] += 0.35
        if refinement_pattern.get("level") == "high":
            scores["AI-Assisted Thinker"] += 0.3

        # AI Checker: 낮은 프롬프트 + 긴 인터벌 + 낮은 수정
        if prompt_pattern.get("level") == "low":
            scores["AI Checker"] += 0.4
        if interval_pattern.get("level") == "long":
            scores["AI Checker"] += 0.3
        if refinement_pattern.get("level") == "low":
            scores["AI Checker"] += 0.2

        # Balanced Collaborator: 중간 값들
        if prompt_pattern.get("level") == "medium":
            scores["Balanced Collaborator"] += 0.3
        if interval_pattern.get("level") == "medium":
            scores["Balanced Collaborator"] += 0.3
        if refinement_pattern.get("level") == "medium":
            scores["Balanced Collaborator"] += 0.25

        # 정규화
        total = sum(scores.values())
        if total > 0:
            scores = {k: round(v / total, 2) for k, v in scores.items()}
        else:
            scores = {k: 0.25 for k in scores}

        state["behavior_scores"] = scores
        state["nodes_executed"] = state.get("nodes_executed", []) + ["behavior_scoring"]
        return state

    async def _node_llm_analysis(self, state: CollaborationState) -> CollaborationState:
        """
        Node 4: LLM 기반 심층 분석
        SpoonAgent를 사용하여 심층 분석 수행
        """
        metrics = state.get("metrics", {})
        patterns = state.get("patterns", {})
        behavior_scores = state.get("behavior_scores", {})

        try:
            if SPOON_GRAPH_AVAILABLE:
                # SpoonAgent를 사용한 LLM 분석
                agent = SpoonAgent(
                    name="CollaborationAnalyzer",
                    instructions="""You are an AI collaboration pattern analyst.
                    Analyze the user's AI interaction patterns and provide insights.
                    Focus on work style, decision-making patterns, and AI utilization habits.
                    Respond in Korean with actionable insights.""",
                    llm_config=LLMConfig(**self.llm_config)
                )

                analysis_prompt = f"""
                다음 AI 협업 데이터를 분석해주세요:

                메트릭:
                - 총 프롬프트 수: {metrics.get('total_prompts', 0)}
                - 평균 프롬프트 간격: {metrics.get('avg_interval', 0)}초
                - 수정 반복 횟수: {metrics.get('refinement_loops', 0)}
                - 의사결정 경계: {metrics.get('decision_boundaries', 0)}

                패턴 분석:
                - 프롬프트 패턴: {patterns.get('prompt', {}).get('description', 'N/A')}
                - 인터벌 패턴: {patterns.get('interval', {}).get('description', 'N/A')}
                - 수정 패턴: {patterns.get('refinement', {}).get('description', 'N/A')}

                행동 점수:
                {behavior_scores}

                3가지 핵심 인사이트를 JSON 형식으로 제공해주세요:
                {{"insights": ["인사이트1", "인사이트2", "인사이트3"]}}
                """

                response = await agent.run(analysis_prompt)
                response_text = str(response)

                # JSON 파싱 시도
                import json
                try:
                    json_start = response_text.find("{")
                    json_end = response_text.rfind("}") + 1
                    if json_start >= 0 and json_end > json_start:
                        llm_result = json.loads(response_text[json_start:json_end])
                        state["llm_insights"] = llm_result.get("insights", [])
                    else:
                        state["llm_insights"] = [response_text[:200]]
                except:
                    state["llm_insights"] = ["AI 분석 완료"]

                state["llm_analysis"] = {
                    "success": True,
                    "provider": self.llm_config.get("provider", "openai")
                }
            else:
                # Fallback 인사이트
                language = state.get("language", "ko")
                is_english = language.lower() == "en"
                state["llm_insights"] = self._generate_fallback_insights(metrics, patterns, is_english)
                state["llm_analysis"] = {"success": True, "provider": "fallback"}

        except Exception as e:
            language = state.get("language", "ko")
            is_english = language.lower() == "en"
            state["llm_insights"] = self._generate_fallback_insights(metrics, patterns, is_english)
            state["llm_analysis"] = {"success": False, "error": str(e)}
            state["errors"] = state.get("errors", []) + [f"LLM analysis error: {str(e)}"]

        state["nodes_executed"] = state.get("nodes_executed", []) + ["llm_analysis"]
        return state

    def _generate_fallback_insights(self, metrics: dict, patterns: dict, is_english: bool = False) -> list:
        """LLM 없이 규칙 기반 인사이트 생성"""
        insights = []

        total_prompts = metrics.get("total_prompts", 0)
        avg_interval = metrics.get("avg_interval", 0)

        if total_prompts > 30:
            insights.append("Active AI utilization is improving work efficiency." if is_english else "활발한 AI 활용으로 업무 효율성을 높이고 있습니다.")
        elif total_prompts < 10:
            insights.append("Selectively using AI to maintain independent judgment." if is_english else "AI를 선택적으로 활용하여 주체적인 판단을 유지하고 있습니다.")

        if avg_interval < 10:
            insights.append("Quick decision cycles are enhancing execution capability." if is_english else "빠른 의사결정 사이클을 통해 실행력을 높이고 있습니다.")
        elif avg_interval > 30:
            insights.append("Taking sufficient thinking time to carefully utilize AI." if is_english else "충분한 사고 시간을 갖고 신중하게 AI를 활용하고 있습니다.")

        if not insights:
            insights.append("Showing a balanced AI collaboration pattern." if is_english else "균형 잡힌 AI 협업 패턴을 보이고 있습니다.")

        return insights

    async def _node_determine_style(self, state: CollaborationState) -> CollaborationState:
        """
        Node 5: 스타일 결정
        점수를 기반으로 최종 협업 스타일 결정
        """
        behavior_scores = state.get("behavior_scores", {})
        language = state.get("language", "ko")
        styles = get_collaboration_styles(language)

        # 최고 점수 스타일 선택
        primary_style = max(behavior_scores, key=behavior_scores.get)
        style_info = styles.get(primary_style, styles["Balanced Collaborator"])

        state["style"] = primary_style
        state["style_description"] = style_info["description"]
        state["relative_styles"] = behavior_scores
        state["strengths"] = style_info["strengths"]
        state["cautions"] = style_info["cautions"]

        state["nodes_executed"] = state.get("nodes_executed", []) + ["determine_style"]
        return state

    async def _node_generate_report(self, state: CollaborationState) -> CollaborationState:
        """
        Node 6: 최종 리포트 생성
        모든 분석 결과를 종합하여 최종 리포트 생성
        """
        metrics = state.get("metrics", {})

        # 추가 필드 계산
        state["aiUsageFrequency"] = self._classify_usage(metrics.get("total_prompts", 0))
        state["avgPromptInterval"] = self._classify_interval(metrics.get("avg_interval", 10))
        state["savedTimeMinutes"] = max(10, metrics.get("total_prompts", 0) * 2)
        state["refinementRate"] = self._classify_refinement_rate(
            metrics.get("refinement_loops", 0),
            metrics.get("total_prompts", 1)
        )
        state["decisionEventFrequency"] = self._classify_decision_freq(
            metrics.get("decision_boundaries", 0),
            metrics.get("event_count", 1)
        )

        state["nodes_executed"] = state.get("nodes_executed", []) + ["generate_report"]
        return state

    def _classify_usage(self, total_prompts: int) -> str:
        if total_prompts > 50:
            return "high"
        elif total_prompts > 20:
            return "medium"
        return "low"

    def _classify_interval(self, avg_interval: float) -> str:
        if avg_interval < 5:
            return "short"
        elif avg_interval < 30:
            return "medium"
        return "long"

    def _classify_refinement_rate(self, loops: int, total: int) -> str:
        rate = loops / max(total, 1)
        if rate > 0.3:
            return "high"
        elif rate > 0.1:
            return "medium"
        return "low"

    def _classify_decision_freq(self, decisions: int, events: int) -> str:
        rate = decisions / max(events, 1)
        if rate > 0.3:
            return "high"
        elif rate > 0.1:
            return "medium"
        return "low"

    # ================================
    # Public API
    # ================================

    async def analyze(self, session_id: str, events: list[dict], language: str = "ko") -> dict:
        """
        Graph 기반 협업 분석 실행

        Args:
            session_id: 세션 ID
            events: 세션 이벤트 목록
            language: 응답 언어 (ko/en, 기본값: ko)

        Returns:
            분석 결과 딕셔너리
        """
        start_time = time.time()
        is_english = language.lower() == "en"

        # 초기 상태 설정
        initial_state: CollaborationState = {
            "session_id": session_id,
            "events": events,
            "nodes_executed": [],
            "errors": [],
            "language": language  # 언어 설정 추가
        }

        try:
            if self.graph and SPOON_GRAPH_AVAILABLE:
                # SpoonOS Graph 실행
                final_state = await self.graph.ainvoke(initial_state)
            else:
                # Fallback: 순차 실행
                final_state = await self._run_fallback(initial_state)

            final_state["execution_time"] = round(time.time() - start_time, 3)

            return self._format_result(final_state, language)

        except Exception as e:
            styles = get_collaboration_styles(language)
            default_style = styles.get("Balanced Collaborator", {})
            return {
                "success": False,
                "error": str(e),
                "style": "Balanced Collaborator",
                "styleDescription": default_style.get("description", "AI와 균형 있게 협업하는 스타일입니다."),
                "execution_time": round(time.time() - start_time, 3)
            }

    async def _run_fallback(self, state: CollaborationState) -> CollaborationState:
        """SpoonOS 미설치 시 폴백 실행"""
        state = await self._node_extract_metrics(state)
        state = await self._node_analyze_patterns(state)
        state = await self._node_behavior_scoring(state)
        state = await self._node_llm_analysis(state)
        state = await self._node_determine_style(state)
        state = await self._node_generate_report(state)
        return state

    def _format_result(self, state: CollaborationState, language: str = "ko") -> dict:
        """최종 결과 포맷팅"""
        styles = get_collaboration_styles(language)
        style_info = styles.get(
            state.get("style", "Balanced Collaborator"),
            styles["Balanced Collaborator"]
        )

        return {
            "success": True,
            "style": state.get("style", "Balanced Collaborator"),
            "styleDescription": state.get("style_description", style_info["description"]),
            "tradeoff": style_info["tradeoff"],
            "relativeStyles": state.get("relative_styles", {}),
            "strengths": state.get("strengths", style_info["strengths"]),
            "cautions": state.get("cautions", style_info["cautions"]),
            "aiUsageFrequency": state.get("aiUsageFrequency", "medium"),
            "avgPromptInterval": state.get("avgPromptInterval", "medium"),
            "savedTimeMinutes": state.get("savedTimeMinutes", 30),
            "refinementRate": state.get("refinementRate", "medium"),
            "decisionEventFrequency": state.get("decisionEventFrequency", "medium"),
            "metrics": state.get("metrics", {}),
            "patterns": state.get("patterns", {}),
            "llmInsights": state.get("llm_insights", []),
            "patternInsights": state.get("pattern_insights", []),
            "graphExecution": {
                "nodesExecuted": state.get("nodes_executed", []),
                "executionTime": state.get("execution_time", 0),
                "errors": state.get("errors", [])
            }
        }
