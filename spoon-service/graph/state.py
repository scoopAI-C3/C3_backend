"""
Collaboration Analysis State
Graph 실행 중 상태를 추적하는 TypedDict 정의
"""

from typing import TypedDict, Optional, Any
from dataclasses import dataclass, field


class CollaborationState(TypedDict, total=False):
    """
    Graph 실행 상태를 관리하는 State 클래스
    SpoonOS StateGraph 패턴을 따름
    """
    # 입력 데이터
    session_id: str
    events: list[dict]

    # 추출된 메트릭
    metrics: dict[str, Any]

    # 패턴 분석 결과
    patterns: dict[str, Any]
    pattern_insights: list[str]

    # 행동 분석 결과
    behavior_analysis: dict[str, Any]
    behavior_scores: dict[str, float]

    # LLM 분석 결과
    llm_analysis: dict[str, Any]
    llm_insights: list[str]

    # 최종 결과
    style: str
    style_description: str
    relative_styles: dict[str, float]
    strengths: list[str]
    cautions: list[str]

    # 실행 메타데이터
    execution_time: float
    nodes_executed: list[str]
    errors: list[str]


@dataclass
class NodeResult:
    """노드 실행 결과"""
    success: bool
    data: dict = field(default_factory=dict)
    error: Optional[str] = None
    next_node: Optional[str] = None


# 스타일 정의
COLLABORATION_STYLES = {
    "AI-Driven Executor": {
        "description": "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.",
        "tradeoff": "판단 근거 축적 감소",
        "strengths": ["해커톤 / 프로토타이핑", "빠른 아이디어 검증"],
        "cautions": ["중요한 의사결정", "장기 전략 수립"],
        "indicators": {
            "high_prompt_count": True,
            "short_interval": True,
            "low_refinement": True
        }
    },
    "AI-Assisted Thinker": {
        "description": "AI를 참고하되 신중하게 판단하는 스타일입니다.",
        "tradeoff": "시간 소요 증가",
        "strengths": ["깊이 있는 분석", "신중한 의사결정"],
        "cautions": ["빠른 결정 필요 시", "단순 반복 작업"],
        "indicators": {
            "medium_prompt_count": True,
            "long_interval": True,
            "high_refinement": True
        }
    },
    "AI Checker": {
        "description": "AI를 검증 도구로 활용하는 스타일입니다.",
        "tradeoff": "AI 활용도 제한",
        "strengths": ["정확성 검증", "품질 관리"],
        "cautions": ["창의적 작업", "새로운 아이디어 탐색"],
        "indicators": {
            "low_prompt_count": True,
            "long_interval": True,
            "low_refinement": True
        }
    },
    "Balanced Collaborator": {
        "description": "AI와 균형 있게 협업하는 스타일입니다.",
        "tradeoff": "균형 잡힌 접근",
        "strengths": ["균형 잡힌 협업", "상황별 유연한 대응"],
        "cautions": ["극단적 시간 압박", "매우 단순한 작업"],
        "indicators": {
            "medium_prompt_count": True,
            "medium_interval": True,
            "medium_refinement": True
        }
    }
}
