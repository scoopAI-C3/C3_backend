"""
Session Metrics Tool
세션 이벤트에서 메트릭을 추출하는 커스텀 툴

spoon_ai/tools 패턴을 따라 구현된 SpoonOS 연동 툴입니다.
"""

from typing import Optional
from .base import BaseTool, ToolParameter, ToolResult


class SessionMetricsTool(BaseTool):
    """
    세션 메트릭 추출 툴

    세션 이벤트 목록에서 분석에 필요한 메트릭을 추출합니다.
    CollaborationAnalyzerTool과 함께 사용됩니다.
    """

    name = "session_metrics"
    description = (
        "Extracts and aggregates metrics from session events. "
        "Computes total prompts, average intervals, decision boundaries, and refinement loops."
    )

    @property
    def parameters(self) -> list[ToolParameter]:
        return [
            ToolParameter(
                name="events",
                type="array",
                description="List of session events with eventType, promptCount, avgPromptInterval, refinementLoop"
            ),
            ToolParameter(
                name="session_id",
                type="string",
                description="Session identifier for tracking",
                required=False
            )
        ]

    async def execute(
        self,
        events: list[dict],
        session_id: Optional[str] = None,
        **kwargs
    ) -> ToolResult:
        """
        Extract metrics from session events

        Args:
            events: List of session event dictionaries
            session_id: Optional session identifier

        Returns:
            ToolResult with extracted metrics
        """
        try:
            if not events:
                return ToolResult(
                    success=True,
                    data={
                        "total_prompts": 0,
                        "avg_prompt_interval": 0.0,
                        "decision_boundaries": 0,
                        "refinement_loops": 0,
                        "event_types": [],
                        "session_id": session_id
                    }
                )

            # Calculate metrics
            total_prompts = sum(
                e.get("promptCount", 0) or 0 for e in events
            )

            intervals = [
                e.get("avgPromptInterval") for e in events
                if e.get("avgPromptInterval") is not None
            ]
            avg_interval = sum(intervals) / len(intervals) if intervals else 0.0

            decision_boundaries = sum(
                1 for e in events if e.get("eventType") == "DECISION_BOUNDARY"
            )

            refinement_loops = sum(
                e.get("refinementLoop", 0) or 0 for e in events
            )

            prompt_lengths = [
                e.get("avgPromptLength") for e in events
                if e.get("avgPromptLength") is not None
            ]
            avg_prompt_length = sum(prompt_lengths) / len(prompt_lengths) if prompt_lengths else 0.0

            event_types = list(set(e.get("eventType", "UNKNOWN") for e in events))

            return ToolResult(
                success=True,
                data={
                    "total_prompts": total_prompts,
                    "avg_prompt_interval": round(avg_interval, 2),
                    "decision_boundaries": decision_boundaries,
                    "refinement_loops": refinement_loops,
                    "avg_prompt_length": round(avg_prompt_length, 2),
                    "event_types": event_types,
                    "event_count": len(events),
                    "session_id": session_id
                }
            )

        except Exception as e:
            return ToolResult(
                success=False,
                error=f"Metrics extraction failed: {str(e)}"
            )
