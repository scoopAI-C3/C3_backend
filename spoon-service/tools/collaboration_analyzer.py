"""
Collaboration Analyzer Tool
AI 협업 스타일 분석을 위한 커스텀 툴

spoon_ai/tools 패턴을 따라 구현된 SpoonOS 연동 툴입니다.
"""

from typing import Optional
from .base import BaseTool, ToolParameter, ToolResult


class CollaborationAnalyzerTool(BaseTool):
    """
    AI 협업 스타일 분석 툴

    세션 이벤트 데이터를 기반으로 사용자의 AI 협업 스타일을 분석합니다.

    Styles:
    - AI-Driven Executor: AI에 크게 의존하며 빠른 결정
    - AI-Assisted Thinker: AI 참고하되 신중한 판단
    - AI Checker: AI를 검증 도구로 활용
    - Balanced Collaborator: AI와 균형 있는 협업
    """

    name = "collaboration_analyzer"
    description = (
        "Analyzes user's AI collaboration style based on session interaction patterns. "
        "Returns style classification, relative style scores, and recommendations."
    )

    @property
    def parameters(self) -> list[ToolParameter]:
        return [
            ToolParameter(
                name="total_prompts",
                type="integer",
                description="Total number of prompts sent during the session"
            ),
            ToolParameter(
                name="avg_prompt_interval",
                type="number",
                description="Average time interval between prompts in seconds"
            ),
            ToolParameter(
                name="decision_boundaries",
                type="integer",
                description="Number of decision boundary events detected"
            ),
            ToolParameter(
                name="refinement_loops",
                type="integer",
                description="Number of refinement/iteration loops",
                required=False
            ),
            ToolParameter(
                name="avg_prompt_length",
                type="number",
                description="Average length of prompts in characters",
                required=False
            )
        ]

    async def execute(
        self,
        total_prompts: int,
        avg_prompt_interval: float,
        decision_boundaries: int,
        refinement_loops: Optional[int] = None,
        avg_prompt_length: Optional[float] = None,
        **kwargs
    ) -> ToolResult:
        """
        Execute collaboration style analysis

        Args:
            total_prompts: Total number of prompts in session
            avg_prompt_interval: Average interval between prompts (seconds)
            decision_boundaries: Number of decision boundary events
            refinement_loops: Number of refinement loops (optional)
            avg_prompt_length: Average prompt length (optional)

        Returns:
            ToolResult with style analysis data
        """
        try:
            # Style determination logic
            style_scores = self._calculate_style_scores(
                total_prompts,
                avg_prompt_interval,
                decision_boundaries,
                refinement_loops or 0
            )

            # Get primary style
            primary_style = max(style_scores, key=style_scores.get)

            # Style descriptions
            style_info = self._get_style_info(primary_style)

            # Calculate saved time estimate
            saved_minutes = self._estimate_saved_time(total_prompts, avg_prompt_interval)

            # AI usage frequency classification
            ai_usage = self._classify_ai_usage(total_prompts)

            # Interval classification
            interval_category = self._classify_interval(avg_prompt_interval)

            return ToolResult(
                success=True,
                data={
                    "style": primary_style,
                    "styleDescription": style_info["description"],
                    "tradeoff": style_info["tradeoff"],
                    "strengths": style_info["strengths"],
                    "cautions": style_info["cautions"],
                    "relativeStyles": style_scores,
                    "aiUsageFrequency": ai_usage,
                    "avgPromptInterval": interval_category,
                    "savedTimeMinutes": saved_minutes,
                    "refinementRate": self._classify_refinement_rate(refinement_loops or 0, total_prompts),
                    "decisionEventFrequency": self._classify_decision_frequency(decision_boundaries, total_prompts),
                    "metrics": {
                        "totalPrompts": total_prompts,
                        "avgInterval": avg_prompt_interval,
                        "decisionBoundaries": decision_boundaries,
                        "refinementLoops": refinement_loops
                    }
                }
            )

        except Exception as e:
            return ToolResult(
                success=False,
                error=f"Analysis failed: {str(e)}"
            )

    def _calculate_style_scores(
        self,
        total_prompts: int,
        avg_interval: float,
        decision_count: int,
        refinement_loops: int
    ) -> dict[str, float]:
        """Calculate relative scores for each collaboration style"""

        # Initialize base scores
        scores = {
            "AI-Driven Executor": 0.0,
            "AI-Assisted Thinker": 0.0,
            "AI Checker": 0.0,
            "Balanced Collaborator": 0.0
        }

        # AI-Driven Executor: high prompts, short intervals
        if total_prompts > 50:
            scores["AI-Driven Executor"] += 0.3
        if avg_interval < 5:
            scores["AI-Driven Executor"] += 0.3

        # AI-Assisted Thinker: decision boundaries, longer intervals
        if decision_count > 5:
            scores["AI-Assisted Thinker"] += 0.3
        if avg_interval > 20:
            scores["AI-Assisted Thinker"] += 0.3

        # AI Checker: low prompts, few decisions
        if total_prompts < 20:
            scores["AI Checker"] += 0.3
        if decision_count < 3:
            scores["AI Checker"] += 0.3

        # Balanced Collaborator: moderate values
        if 20 <= total_prompts <= 50:
            scores["Balanced Collaborator"] += 0.25
        if 5 <= avg_interval <= 20:
            scores["Balanced Collaborator"] += 0.25
        if 3 <= decision_count <= 5:
            scores["Balanced Collaborator"] += 0.2

        # Refinement loops indicate thoughtful iteration
        if refinement_loops > 3:
            scores["AI-Assisted Thinker"] += 0.1
            scores["Balanced Collaborator"] += 0.1

        # Normalize scores to sum to 1.0
        total = sum(scores.values())
        if total > 0:
            scores = {k: round(v / total, 2) for k, v in scores.items()}
        else:
            # Default balanced distribution
            scores = {k: 0.25 for k in scores}

        return scores

    def _get_style_info(self, style: str) -> dict:
        """Get description, tradeoff, strengths, and cautions for each style"""
        info = {
            "AI-Driven Executor": {
                "description": "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.",
                "tradeoff": "판단 근거 축적 감소",
                "strengths": ["해커톤 / 프로토타이핑", "빠른 아이디어 검증"],
                "cautions": ["중요한 의사결정", "장기 전략 수립"]
            },
            "AI-Assisted Thinker": {
                "description": "AI를 참고하되 신중하게 판단하는 스타일입니다.",
                "tradeoff": "시간 소요 증가",
                "strengths": ["깊이 있는 분석", "신중한 의사결정"],
                "cautions": ["빠른 결정 필요 시", "단순 반복 작업"]
            },
            "AI Checker": {
                "description": "AI를 검증 도구로 활용하는 스타일입니다.",
                "tradeoff": "AI 활용도 제한",
                "strengths": ["정확성 검증", "품질 관리"],
                "cautions": ["창의적 작업", "새로운 아이디어 탐색"]
            },
            "Balanced Collaborator": {
                "description": "AI와 균형 있게 협업하는 스타일입니다.",
                "tradeoff": "균형 잡힌 접근",
                "strengths": ["균형 잡힌 협업", "상황별 유연한 대응"],
                "cautions": ["극단적 시간 압박", "매우 단순한 작업"]
            }
        }
        return info.get(style, info["Balanced Collaborator"])

    def _classify_refinement_rate(self, refinement_loops: int, total_prompts: int) -> str:
        """Classify refinement rate based on loops vs total prompts"""
        if total_prompts == 0:
            return "medium"
        rate = refinement_loops / total_prompts
        if rate >= 0.3:
            return "high"
        elif rate >= 0.1:
            return "medium"
        return "low"

    def _classify_decision_frequency(self, decision_count: int, total_prompts: int) -> str:
        """Classify decision event frequency"""
        if total_prompts == 0:
            return "medium"
        rate = decision_count / total_prompts
        if rate >= 0.3:
            return "high"
        elif rate >= 0.1:
            return "medium"
        return "low"

    def _estimate_saved_time(self, total_prompts: int, avg_interval: float) -> int:
        """Estimate time saved by using AI"""
        base_time = total_prompts * 2  # 2 minutes per prompt equivalent
        efficiency_factor = 1.0 if avg_interval < 10 else 0.8
        return max(10, int(base_time * efficiency_factor))

    def _classify_ai_usage(self, total_prompts: int) -> str:
        """Classify AI usage frequency"""
        if total_prompts > 50:
            return "high"
        elif total_prompts > 20:
            return "medium"
        return "low"

    def _classify_interval(self, avg_interval: float) -> str:
        """Classify average prompt interval"""
        if avg_interval < 5:
            return "short"
        elif avg_interval < 30:
            return "medium"
        return "long"
