# C3 SpoonOS 기술 설계 문서

## 개요

이 문서는 C3 AI 협업 분석 서비스의 SpoonOS 연동 기술을 설명합니다.

### 해커톤 기술 요건 충족 현황

| 요구사항 | 상태 | 구현 내용 |
|---------|------|----------|
| spoon_ai/llm 사용 | ✅ | `SpoonAgent`, `LLMConfig` |
| spoon_ai/tools 패턴 | ✅ | `BaseTool` 상속, 커스텀 툴 2개 |
| **Graph + Agent (보너스)** | ✅ | `CollaborationAnalysisGraph` |

---

## 아키텍처

```
spoon-service/
├── main.py                          # FastAPI 서비스
├── tools/                           # Custom Tools (spoon_ai/tools 패턴)
│   ├── __init__.py
│   ├── base.py                      # BaseTool 추상 클래스
│   ├── collaboration_analyzer.py    # 협업 스타일 분석 툴
│   └── session_metrics.py           # 세션 메트릭 추출 툴
├── graph/                           # Graph + Agent (보너스)
│   ├── __init__.py
│   ├── state.py                     # CollaborationState 정의
│   └── collaboration_graph.py       # StateGraph 기반 분석기
├── TOOL_DESIGN.md                   # 본 문서
└── README.md
```

---

## Part 1: Custom Tools (spoon_ai/tools)

### 1.1 CollaborationAnalyzerTool

**목적**: 사용자의 AI 협업 스타일을 분석하고 분류

```python
class CollaborationAnalyzerTool(BaseTool):
    name = "collaboration_analyzer"
    description = "Analyzes user's AI collaboration style..."
```

**파라미터**:

| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| total_prompts | integer | Yes | 총 프롬프트 수 |
| avg_prompt_interval | number | Yes | 평균 프롬프트 간격 (초) |
| decision_boundaries | integer | Yes | 의사결정 경계 이벤트 수 |
| refinement_loops | integer | No | 반복 수정 횟수 |

**출력**:
```json
{
  "style": "Balanced Collaborator",
  "styleDescription": "AI와 균형 있게 협업하는 스타일입니다.",
  "relativeStyles": { ... },
  "strengths": ["...", "..."],
  "cautions": ["...", "..."]
}
```

### 1.2 SessionMetricsTool

**목적**: 세션 이벤트에서 분석용 메트릭 추출

```python
class SessionMetricsTool(BaseTool):
    name = "session_metrics"
    description = "Extracts metrics from session events..."
```

**파라미터**:

| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| events | array | Yes | 세션 이벤트 목록 |
| session_id | string | No | 세션 식별자 |

---

## Part 2: Graph + Agent (보너스 요건)

### 2.1 개요

SpoonOS의 `StateGraph` 패턴을 활용하여 다단계 분석 파이프라인을 구현합니다.

```python
from spoon_ai.graph import StateGraph, START, END

graph = StateGraph(CollaborationState)
graph.add_node("extract_metrics", ...)
graph.add_edge(START, "extract_metrics")
```

### 2.2 Graph 구조

```
    START
      │
      ▼
┌─────────────────────┐
│   extract_metrics   │  ← 메트릭 추출
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   analyze_patterns  │  ← 병렬 패턴 분석
│  ┌───┬───┬───┐      │
│  │ P │ I │ R │      │   P: Prompt Pattern
│  └───┴───┴───┘      │   I: Interval Pattern
└──────────┬──────────┘   R: Refinement Pattern
           │
           ▼
┌─────────────────────┐
│  behavior_scoring   │  ← 행동 점수화
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│    llm_analysis     │  ← LLM 심층 분석
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   determine_style   │  ← 스타일 결정
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│   generate_report   │  ← 리포트 생성
└──────────┬──────────┘
           │
           ▼
          END
```

### 2.3 노드 상세

| 노드 | 역할 | 병렬 처리 |
|------|------|----------|
| extract_metrics | 이벤트에서 메트릭 추출 | No |
| analyze_patterns | 3가지 패턴 분석 | Yes (asyncio.gather) |
| behavior_scoring | 스타일별 점수 계산 | No |
| llm_analysis | SpoonAgent로 인사이트 생성 | No |
| determine_style | 최종 스타일 결정 | No |
| generate_report | 리포트 필드 생성 | No |

### 2.4 State 정의

```python
class CollaborationState(TypedDict, total=False):
    # 입력
    session_id: str
    events: list[dict]

    # 중간 결과
    metrics: dict[str, Any]
    patterns: dict[str, Any]
    behavior_scores: dict[str, float]

    # LLM 분석
    llm_insights: list[str]
    pattern_insights: list[str]

    # 최종 결과
    style: str
    relative_styles: dict[str, float]

    # 메타데이터
    nodes_executed: list[str]
    execution_time: float
```

### 2.5 병렬 패턴 분석

```python
async def _node_analyze_patterns(self, state):
    # 3가지 패턴을 병렬로 분석
    patterns = await asyncio.gather(
        self._analyze_prompt_pattern(metrics),
        self._analyze_interval_pattern(metrics),
        self._analyze_refinement_pattern(metrics)
    )
```

---

## API 엔드포인트

### 기본 분석

```
POST /analyze
```

Custom Tools를 사용한 기본 분석

### Graph 기반 분석 (보너스)

```
POST /analyze/graph
```

StateGraph 기반 심층 분석. 추가 필드 포함:
- `patterns`: 패턴 분석 상세
- `llmInsights`: LLM 생성 인사이트
- `graphExecution`: 실행 메타데이터

### Graph 정보 조회

```
GET /graph/info
```

Graph 구조 및 노드 정보 조회

---

## 데이터 흐름

```
┌─────────────────┐
│  Session Events │
└────────┬────────┘
         │
         ▼
┌─────────────────────────────────────────────┐
│            CollaborationAnalysisGraph       │
│                                             │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐       │
│  │ Metrics │→│ Patterns│→│ Scoring │       │
│  └─────────┘ └─────────┘ └─────────┘       │
│                    │                        │
│                    ▼                        │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐       │
│  │   LLM   │→│  Style  │→│ Report  │       │
│  └─────────┘ └─────────┘ └─────────┘       │
│                                             │
└─────────────────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────┐
│  GraphAnalysisResult                        │
│  - style, relativeStyles                    │
│  - patterns, metrics                        │
│  - llmInsights, patternInsights            │
│  - graphExecution (노드 실행 이력)          │
└─────────────────────────────────────────────┘
```

---

## 사용 예시

### Graph 분석 요청

```bash
curl -X POST http://localhost:8000/analyze/graph \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "test-123",
    "events": [
      {"eventType": "PROMPT_SUBMIT", "promptCount": 5, "avgPromptInterval": 8.5},
      {"eventType": "DECISION_BOUNDARY", "promptCount": 3}
    ]
  }'
```

### 응답 예시

```json
{
  "success": true,
  "style": "AI-Driven Executor",
  "styleDescription": "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.",
  "relativeStyles": {
    "AI-Driven Executor": 0.45,
    "AI-Assisted Thinker": 0.20,
    "AI Checker": 0.15,
    "Balanced Collaborator": 0.20
  },
  "patterns": {
    "prompt": {"level": "medium", "score": 0.5},
    "interval": {"level": "short", "score": 0.9},
    "refinement": {"level": "low", "score": 0.2}
  },
  "llmInsights": [
    "빠른 의사결정 사이클을 통해 실행력을 높이고 있습니다."
  ],
  "graphExecution": {
    "nodesExecuted": ["extract_metrics", "analyze_patterns", "behavior_scoring", "llm_analysis", "determine_style", "generate_report"],
    "executionTime": 1.234
  }
}
```

---

## 확장 가이드

### 새 노드 추가

```python
async def _node_new_analysis(self, state: CollaborationState) -> CollaborationState:
    # 분석 로직
    state["new_field"] = result
    state["nodes_executed"].append("new_analysis")
    return state

# Graph에 추가
graph.add_node("new_analysis", self._node_new_analysis)
graph.add_edge("determine_style", "new_analysis")
graph.add_edge("new_analysis", "generate_report")
```

### 조건부 라우팅 추가

```python
def should_run_deep_analysis(state):
    if state["metrics"]["total_prompts"] > 50:
        return "deep_analysis"
    return "generate_report"

graph.add_conditional_edges(
    "behavior_scoring",
    should_run_deep_analysis,
    {"deep_analysis": "deep_analysis", "generate_report": "generate_report"}
)
```

---

## 결론

C3 프로젝트는 SpoonOS의 세 가지 핵심 기술을 모두 활용합니다:

1. **spoon_ai/llm**: `SpoonAgent`, `LLMConfig`
2. **spoon_ai/tools**: `BaseTool` 패턴의 커스텀 툴
3. **Graph + Agent**: `StateGraph` 기반 다단계 분석 (보너스)

이를 통해 해커톤 최소 요건과 보너스 요건을 모두 충족합니다.
