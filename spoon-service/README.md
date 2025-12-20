# C3 SpoonOS Analyzer

SpoonOS 통합 프로토콜 레이어를 통해 LLM을 호출하여 AI 협업 스타일을 분석하는 Python 서비스입니다.

## 주요 기능

- **SpoonOS LLM 통합**: `spoon-ai-sdk`를 통한 LLM 호출
- **Custom Tools**: `spoon_ai/tools` 패턴을 따르는 커스텀 툴 구현
  - `CollaborationAnalyzerTool`: AI 협업 스타일 분석
  - `SessionMetricsTool`: 세션 메트릭 추출
- **Fallback 지원**: API KEY 없이도 규칙 기반 분석 가능

## 설치

```bash
cd spoon-service

# 가상환경 생성 (Python 3.12+)
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate

# 의존성 설치
pip install -r requirements.txt
```

## 환경 설정

`.env` 파일 생성:
```bash
cp .env.example .env
```

`.env` 파일 수정:
```
OPENAI_API_KEY=sk-your-api-key-here
PORT=8000
```

## 실행

```bash
python main.py
```

서버가 `http://localhost:8000`에서 실행됩니다.

## API 엔드포인트

### Health Check
```
GET /health
```

응답:
```json
{
  "status": "healthy",
  "spoon_available": true,
  "openai_configured": true,
  "tools": ["collaboration_analyzer", "session_metrics"]
}
```

### 사용 가능한 Tools 조회
```
GET /tools
```

응답:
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

### 세션 분석
```
POST /analyze
Content-Type: application/json

{
  "sessionId": "abc123",
  "events": [
    {
      "eventType": "INTERACTION_SUMMARY",
      "promptCount": 10,
      "avgPromptInterval": 5.5,
      "avgPromptLength": 50.0,
      "refinementLoop": 2
    }
  ]
}
```

응답:
```json
{
  "style": "Balanced Collaborator",
  "styleDescription": "AI와 균형 있게 협업하는 스타일입니다.",
  "aiUsageFrequency": "medium",
  "avgPromptInterval": "medium",
  "savedTimeMinutes": 30,
  "tradeoff": "균형 잡힌 접근",
  "relativeStyles": {
    "AI-Driven Executor": 0.2,
    "AI-Assisted Thinker": 0.25,
    "AI Checker": 0.2,
    "Balanced Collaborator": 0.35
  }
}
```

## 프로젝트 구조

```
spoon-service/
├── main.py              # FastAPI 서비스 진입점
├── tools/
│   ├── __init__.py      # 툴 패키지 초기화
│   ├── base.py          # BaseTool 추상 클래스
│   ├── collaboration_analyzer.py  # 협업 스타일 분석 툴
│   └── session_metrics.py         # 세션 메트릭 추출 툴
├── requirements.txt     # Python 의존성
├── Dockerfile           # Docker 빌드 파일
├── .env.example         # 환경변수 예시
├── TOOL_DESIGN.md       # 커스텀 툴 설계 문서
└── README.md            # 본 문서
```

## Custom Tools 설계

커스텀 툴은 `spoon_ai/tools` 패턴을 따릅니다. 자세한 내용은 [TOOL_DESIGN.md](./TOOL_DESIGN.md)를 참조하세요.

### 툴 구현 패턴

```python
from tools.base import BaseTool, ToolParameter, ToolResult

class MyCustomTool(BaseTool):
    name = "my_custom_tool"
    description = "Description of what the tool does"

    @property
    def parameters(self) -> list[ToolParameter]:
        return [
            ToolParameter(
                name="input_param",
                type="string",
                description="Parameter description"
            )
        ]

    async def execute(self, input_param: str, **kwargs) -> ToolResult:
        # Tool logic here
        return ToolResult(success=True, data={"result": "..."})
```

## Docker 실행

```bash
docker build -t c3-spoon-service .
docker run -p 8000:8000 -e OPENAI_API_KEY=sk-xxx c3-spoon-service
```

## 해커톤 기술 요건 충족

| 요구사항 | 상태 | 구현 내용 |
|---------|------|----------|
| spoon_ai/llm 사용 | ✅ | `SpoonAgent`, `LLMConfig` 사용 |
| spoon_ai/tools 패턴 | ✅ | `BaseTool` 상속, 커스텀 툴 구현 |
| 커스텀 툴 정의 | ✅ | 2개 툴 (`collaboration_analyzer`, `session_metrics`) |
| 설계 문서 | ✅ | `TOOL_DESIGN.md` 제공 |
| Fallback 지원 | ✅ | API KEY 없이도 동작 |
