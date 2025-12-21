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
    language: str  # 응답 언어 (ko/en)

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


# 스타일 정의 (한국어)
COLLABORATION_STYLES_KO = {
    "AI-Driven Executor": {
        "description": "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.",
        "tradeoff": "판단 근거 축적 감소",
        "strengths": ["해커톤 / 프로토타이핑", "빠른 아이디어 검증"],
        "cautions": ["중요한 의사결정", "장기 전략 수립"],
    },
    "AI-Assisted Thinker": {
        "description": "AI를 참고하되 신중하게 판단하는 스타일입니다.",
        "tradeoff": "시간 소요 증가",
        "strengths": ["깊이 있는 분석", "신중한 의사결정"],
        "cautions": ["빠른 결정 필요 시", "단순 반복 작업"],
    },
    "AI Checker": {
        "description": "AI를 검증 도구로 활용하는 스타일입니다.",
        "tradeoff": "AI 활용도 제한",
        "strengths": ["정확성 검증", "품질 관리"],
        "cautions": ["창의적 작업", "새로운 아이디어 탐색"],
    },
    "Balanced Collaborator": {
        "description": "AI와 균형 있게 협업하는 스타일입니다.",
        "tradeoff": "균형 잡힌 접근",
        "strengths": ["균형 잡힌 협업", "상황별 유연한 대응"],
        "cautions": ["극단적 시간 압박", "매우 단순한 작업"],
    }
}

# 스타일 정의 (영어)
COLLABORATION_STYLES_EN = {
    "AI-Driven Executor": {
        "description": "A style that heavily relies on AI and makes quick decisions.",
        "tradeoff": "Reduced accumulation of decision rationale",
        "strengths": ["Hackathons / Prototyping", "Quick idea validation"],
        "cautions": ["Important decision-making", "Long-term strategy planning"],
    },
    "AI-Assisted Thinker": {
        "description": "A style that references AI but makes careful judgments.",
        "tradeoff": "Increased time consumption",
        "strengths": ["In-depth analysis", "Careful decision-making"],
        "cautions": ["When quick decisions are needed", "Simple repetitive tasks"],
    },
    "AI Checker": {
        "description": "A style that uses AI as a verification tool.",
        "tradeoff": "Limited AI utilization",
        "strengths": ["Accuracy verification", "Quality management"],
        "cautions": ["Creative work", "Exploring new ideas"],
    },
    "Balanced Collaborator": {
        "description": "A style that collaborates with AI in a balanced manner.",
        "tradeoff": "Balanced approach",
        "strengths": ["Balanced collaboration", "Flexible response to situations"],
        "cautions": ["Extreme time pressure", "Very simple tasks"],
    }
}

def get_collaboration_styles(language: str = "ko") -> dict:
    """언어에 따른 스타일 정의 반환"""
    if language.lower() == "en":
        return COLLABORATION_STYLES_EN
    return COLLABORATION_STYLES_KO

# 기존 호환성을 위한 기본값 (한국어)
COLLABORATION_STYLES = COLLABORATION_STYLES_KO
