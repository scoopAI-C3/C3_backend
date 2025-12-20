# C3 Custom Tools 설계 문서

## 개요

이 문서는 C3 AI 협업 분석 서비스에서 사용하는 커스텀 툴의 설계를 설명합니다.
spoon-core의 `spoon_ai/tools` 패턴을 따라 구현되었습니다.

## 아키텍처

```
spoon-service/
├── tools/
│   ├── __init__.py              # 툴 패키지 초기화
│   ├── base.py                  # BaseTool 추상 클래스
│   ├── collaboration_analyzer.py # AI 협업 스타일 분석 툴
│   └── session_metrics.py       # 세션 메트릭 추출 툴
└── main.py                      # FastAPI 서비스 (툴 통합)
```

## 툴 목록

### 1. CollaborationAnalyzerTool

**목적**: 사용자의 AI 협업 스타일을 분석하고 분류합니다.

**인터페이스**:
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
| avg_prompt_length | number | No | 평균 프롬프트 길이 |

**출력**:
```json
{
  "style": "Balanced Collaborator",
  "styleDescription": "AI와 균형 있게 협업하는 스타일입니다.",
  "tradeoff": "균형 잡힌 접근",
  "relativeStyles": {
    "AI-Driven Executor": 0.2,
    "AI-Assisted Thinker": 0.25,
    "AI Checker": 0.2,
    "Balanced Collaborator": 0.35
  },
  "aiUsageFrequency": "medium",
  "avgPromptInterval": "medium",
  "savedTimeMinutes": 30
}
```

**스타일 분류 로직**:
- **AI-Driven Executor**: 높은 프롬프트 수(>50) + 짧은 간격(<5초)
- **AI-Assisted Thinker**: 많은 의사결정 경계(>5) + 긴 간격(>20초)
- **AI Checker**: 낮은 프롬프트 수(<20) + 적은 의사결정 경계(<3)
- **Balanced Collaborator**: 중간 범위의 모든 메트릭

---

### 2. SessionMetricsTool

**목적**: 세션 이벤트 목록에서 분석에 필요한 메트릭을 추출합니다.

**인터페이스**:
```python
class SessionMetricsTool(BaseTool):
    name = "session_metrics"
    description = "Extracts and aggregates metrics from session events..."
```

**파라미터**:
| 파라미터 | 타입 | 필수 | 설명 |
|---------|------|------|------|
| events | array | Yes | 세션 이벤트 목록 |
| session_id | string | No | 세션 식별자 |

**입력 이벤트 형식**:
```json
{
  "eventType": "INTERACTION_SUMMARY",
  "promptCount": 10,
  "avgPromptInterval": 5.5,
  "avgPromptLength": 50.0,
  "refinementLoop": 2
}
```

**출력**:
```json
{
  "total_prompts": 25,
  "avg_prompt_interval": 8.5,
  "decision_boundaries": 3,
  "refinement_loops": 5,
  "avg_prompt_length": 45.0,
  "event_types": ["INTERACTION_SUMMARY", "DECISION_BOUNDARY"],
  "event_count": 10,
  "session_id": "abc123"
}
```

---

## 툴 통합 패턴

### spoon-core 호환성

이 툴들은 `spoon_ai/tools/base.py` 패턴을 따릅니다:

```python
from tools.base import BaseTool, ToolParameter, ToolResult

class CustomTool(BaseTool):
    name = "tool_name"
    description = "Tool description"

    @property
    def parameters(self) -> list[ToolParameter]:
        return [...]

    async def execute(self, **kwargs) -> ToolResult:
        # Implementation
        return ToolResult(success=True, data={...})
```

### SpoonAgent 통합

```python
from spoon_ai import SpoonAgent
from spoon_ai.llm import LLMConfig

# 툴을 OpenAI function 형식으로 변환
tools = [
    collaboration_tool.to_openai_function(),
    metrics_tool.to_openai_function()
]

# SpoonAgent에 툴 등록
agent = SpoonAgent(
    name="C3_Analyzer",
    instructions=SYSTEM_PROMPT,
    llm_config=LLMConfig(...),
    tools=tools
)
```

---

## 데이터 흐름

```
┌─────────────────┐
│  Session Events │
└────────┬────────┘
         │
         ▼
┌─────────────────────────┐
│   SessionMetricsTool    │
│   (메트릭 추출)          │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────┐
│ CollaborationAnalyzerTool│
│   (스타일 분석)          │
└────────┬────────────────┘
         │
         ▼
┌─────────────────────────┐
│   SpoonAgent + LLM      │
│   (분석 강화, 선택적)    │
└────────┬────────────────┘
         │
         ▼
┌─────────────────┐
│  Analysis Result │
└─────────────────┘
```

---

## 에러 처리

모든 툴은 `ToolResult`를 반환합니다:

```python
class ToolResult(BaseModel):
    success: bool
    data: Any = None
    error: Optional[str] = None
```

- `success=True`: 정상 실행, `data`에 결과 포함
- `success=False`: 실패, `error`에 에러 메시지 포함

### 폴백 전략

1. SpoonOS + LLM 분석 시도
2. 실패 시 → Custom Tools만 사용
3. Tools도 실패 시 → 기본값 반환

---

## API 엔드포인트

### GET /tools
사용 가능한 커스텀 툴 목록 조회

**응답**:
```json
{
  "tools": [
    {
      "name": "collaboration_analyzer",
      "description": "Analyzes user's AI collaboration style...",
      "parameters": [...]
    },
    {
      "name": "session_metrics",
      "description": "Extracts and aggregates metrics...",
      "parameters": [...]
    }
  ]
}
```

---

## 확장 가이드

새로운 툴 추가 시:

1. `tools/` 디렉토리에 새 파일 생성
2. `BaseTool` 클래스 상속
3. `name`, `description`, `parameters`, `execute()` 구현
4. `tools/__init__.py`에 등록
5. `main.py`에서 인스턴스 생성 및 통합

```python
# tools/new_tool.py
from .base import BaseTool, ToolParameter, ToolResult

class NewTool(BaseTool):
    name = "new_tool"
    description = "Description of the new tool"

    @property
    def parameters(self) -> list[ToolParameter]:
        return [
            ToolParameter(name="param1", type="string", description="...")
        ]

    async def execute(self, param1: str, **kwargs) -> ToolResult:
        # Implementation
        return ToolResult(success=True, data={"result": "..."})
```

---

## 요구사항 충족 확인

| 요구사항 | 상태 | 구현 내용 |
|---------|------|----------|
| spoon_ai/llm 패턴 | ✅ | `SpoonAgent`, `LLMConfig` 사용 |
| spoon_ai/tools 패턴 | ✅ | `BaseTool` 상속, `execute()` 구현 |
| 커스텀 툴 정의 | ✅ | 2개 툴 구현 |
| 설계 문서 | ✅ | 본 문서 |
