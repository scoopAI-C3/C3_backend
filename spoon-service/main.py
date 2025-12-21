"""
C3 AI Collaboration Analyzer - SpoonOS Integration
Spoon의 통합 프로토콜 레이어를 통해 LLM을 호출하여 AI 협업 스타일 분석

Features:
- Custom Tools: CollaborationAnalyzerTool, SessionMetricsTool
- Graph + Agent: CollaborationAnalysisGraph (해커톤 보너스)

해커톤 기술 요건:
- spoon_ai/llm ✅
- spoon_ai/tools ✅
- Graph + Agent ✅ (보너스)
"""

import os
import json
from typing import Optional, Any
from dotenv import load_dotenv
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

# Load environment variables
load_dotenv()

# Custom Tools
from tools import CollaborationAnalyzerTool, SessionMetricsTool

# Graph-based Analysis (보너스 요건)
from graph import CollaborationAnalysisGraph

# SpoonOS imports
try:
    from spoon_ai import SpoonAgent
    from spoon_ai.llm import LLMConfig
    SPOON_AVAILABLE = True
except ImportError:
    SPOON_AVAILABLE = False
    print("Warning: spoon-ai-sdk not installed. Using fallback mode.")

# Graph availability check
try:
    from spoon_ai.graph import StateGraph
    SPOON_GRAPH_AVAILABLE = True
except ImportError:
    SPOON_GRAPH_AVAILABLE = False
    print("Warning: spoon-ai graph module not available. Using fallback graph.")

app = FastAPI(
    title="C3 SpoonOS Analyzer",
    description="AI 협업 스타일 분석 서비스 (SpoonOS 통합, Custom Tools + Graph 지원)",
    version="2.0.0"
)

# CORS 설정
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Initialize custom tools
collaboration_tool = CollaborationAnalyzerTool()
metrics_tool = SessionMetricsTool()

# Initialize graph analyzer
graph_analyzer = CollaborationAnalysisGraph(
    llm_config={
        "provider": "openai",
        "model": "gpt-4o-mini",
        "temperature": 0.7,
        "max_tokens": 1000
    }
)


# ================================
# Request/Response Models
# ================================

class SessionEvent(BaseModel):
    eventType: str
    promptCount: Optional[int] = None
    avgPromptInterval: Optional[float] = None
    avgPromptLength: Optional[float] = None
    refinementLoop: Optional[int] = None
    domain: Optional[str] = None


class AnalyzeRequest(BaseModel):
    sessionId: str
    events: list[SessionEvent]
    language: str = "ko"  # 언어 설정 (ko/en, 기본값: ko)


class AnalysisResult(BaseModel):
    style: str
    styleDescription: str
    aiUsageFrequency: str
    avgPromptInterval: str
    savedTimeMinutes: int
    tradeoff: str
    relativeStyles: dict


class GraphAnalysisResult(BaseModel):
    """Graph 기반 분석 결과 (상세 정보 포함)"""
    success: bool
    style: str
    styleDescription: str
    tradeoff: str
    relativeStyles: dict[str, float]
    strengths: list[str]
    cautions: list[str]
    aiUsageFrequency: str
    avgPromptInterval: str
    savedTimeMinutes: int
    refinementRate: str
    decisionEventFrequency: str
    metrics: Optional[dict] = None
    patterns: Optional[dict] = None
    llmInsights: Optional[list[str]] = None
    patternInsights: Optional[list[str]] = None
    graphExecution: Optional[dict] = None


# ================================
# System Prompt
# ================================

SYSTEM_PROMPT = """You are an AI collaboration style analyzer. You have access to specialized tools for analyzing session data.

Use the following tools to analyze user interactions:
1. session_metrics: Extract metrics from session events
2. collaboration_analyzer: Analyze collaboration style based on metrics

Always use these tools to provide accurate analysis. After using the tools, synthesize the results into a comprehensive analysis.

Respond ONLY in valid JSON format with these exact fields:
{
    "style": "style name",
    "styleDescription": "detailed description in Korean",
    "aiUsageFrequency": "high or medium or low",
    "avgPromptInterval": "short or medium or long",
    "savedTimeMinutes": number,
    "tradeoff": "tradeoff description in Korean",
    "relativeStyles": {
        "AI-Driven Executor": 0.0 to 1.0,
        "AI-Assisted Thinker": 0.0 to 1.0,
        "AI Checker": 0.0 to 1.0,
        "Balanced Collaborator": 0.0 to 1.0
    }
}"""


# ================================
# Helper Functions
# ================================

def get_tools_for_agent() -> list[dict]:
    """Get tool definitions for SpoonAgent"""
    return [
        collaboration_tool.to_openai_function(),
        metrics_tool.to_openai_function()
    ]


def events_to_dict(events: list[SessionEvent]) -> list[dict]:
    """Convert SessionEvent list to dict list"""
    return [
        {
            "eventType": e.eventType,
            "promptCount": e.promptCount,
            "avgPromptInterval": e.avgPromptInterval,
            "avgPromptLength": e.avgPromptLength,
            "refinementLoop": e.refinementLoop,
            "domain": e.domain
        }
        for e in events
    ]


async def analyze_with_tools(events: list[SessionEvent]) -> dict:
    """Custom Tools를 사용한 분석"""
    events_data = events_to_dict(events)

    # Step 1: Extract metrics
    metrics_result = await metrics_tool.execute(events=events_data)
    if not metrics_result.success:
        raise Exception(f"Metrics extraction failed: {metrics_result.error}")

    metrics = metrics_result.data

    # Step 2: Analyze collaboration style
    analysis_result = await collaboration_tool.execute(
        total_prompts=metrics["total_prompts"],
        avg_prompt_interval=metrics["avg_prompt_interval"],
        decision_boundaries=metrics["decision_boundaries"],
        refinement_loops=metrics["refinement_loops"],
        avg_prompt_length=metrics.get("avg_prompt_length")
    )

    if not analysis_result.success:
        raise Exception(f"Analysis failed: {analysis_result.error}")

    return analysis_result.data


async def enhance_with_llm(metrics: dict, analysis: dict) -> dict:
    """LLM으로 분석 강화"""
    if not SPOON_AVAILABLE or not os.getenv("OPENAI_API_KEY"):
        return analysis

    try:
        agent = SpoonAgent(
            name="C3_Analyzer",
            instructions=SYSTEM_PROMPT,
            llm_config=LLMConfig(
                provider="openai",
                model="gpt-4o-mini",
                temperature=0.7,
                max_tokens=1000
            ),
            tools=get_tools_for_agent()
        )

        enhanced_prompt = f"""Based on the tool analysis results, provide the final assessment:

Tool Results:
- Metrics: {json.dumps(metrics, ensure_ascii=False)}
- Analysis: {json.dumps(analysis, ensure_ascii=False)}

Provide the final JSON response with any additional insights from the LLM."""

        response = await agent.run(enhanced_prompt)
        response_text = str(response)

        json_start = response_text.find("{")
        json_end = response_text.rfind("}") + 1

        if json_start >= 0 and json_end > json_start:
            return json.loads(response_text[json_start:json_end])

    except Exception as e:
        print(f"LLM enhancement failed: {e}")

    return analysis


def get_default_result() -> dict:
    """기본 분석 결과"""
    return {
        "style": "Balanced Collaborator",
        "styleDescription": "AI와 균형 있게 협업하는 스타일입니다.",
        "aiUsageFrequency": "medium",
        "avgPromptInterval": "medium",
        "savedTimeMinutes": 30,
        "tradeoff": "균형 잡힌 접근",
        "relativeStyles": {
            "AI-Driven Executor": 0.25,
            "AI-Assisted Thinker": 0.25,
            "AI Checker": 0.25,
            "Balanced Collaborator": 0.25
        }
    }


# ================================
# API Endpoints
# ================================

@app.get("/health")
async def health_check():
    """헬스 체크"""
    return {
        "status": "healthy",
        "spoon_available": SPOON_AVAILABLE,
        "spoon_graph_available": SPOON_GRAPH_AVAILABLE,
        "openai_configured": bool(os.getenv("OPENAI_API_KEY")),
        "features": {
            "tools": [collaboration_tool.name, metrics_tool.name],
            "graph": "CollaborationAnalysisGraph"
        }
    }


@app.get("/tools")
async def list_tools():
    """사용 가능한 Custom Tools 목록"""
    return {
        "tools": [
            {
                "name": collaboration_tool.name,
                "description": collaboration_tool.description,
                "parameters": [p.model_dump() for p in collaboration_tool.parameters]
            },
            {
                "name": metrics_tool.name,
                "description": metrics_tool.description,
                "parameters": [p.model_dump() for p in metrics_tool.parameters]
            }
        ]
    }


@app.get("/graph/info")
async def graph_info():
    """Graph 분석기 정보 (해커톤 보너스 요건)"""
    return {
        "name": "CollaborationAnalysisGraph",
        "description": "SpoonOS Graph + Agent 패턴을 활용한 AI 협업 스타일 분석",
        "nodes": [
            {"name": "extract_metrics", "description": "세션 이벤트에서 메트릭 추출"},
            {"name": "analyze_patterns", "description": "병렬 패턴 분석 (prompt, interval, refinement)"},
            {"name": "behavior_scoring", "description": "행동 점수화"},
            {"name": "llm_analysis", "description": "LLM 기반 심층 분석"},
            {"name": "determine_style", "description": "스타일 결정"},
            {"name": "generate_report", "description": "최종 리포트 생성"}
        ],
        "spoon_graph_available": SPOON_GRAPH_AVAILABLE,
        "hackathon_bonus": "Graph + Agent 기술 활용 ✅"
    }


@app.post("/analyze", response_model=AnalysisResult)
async def analyze_session(request: AnalyzeRequest):
    """
    세션 분석 (기본 API)

    - Custom Tools (CollaborationAnalyzerTool, SessionMetricsTool) 사용
    - SpoonOS LLM으로 분석 강화
    - 실패 시 폴백
    """
    try:
        result = await analyze_with_tools(request.events)

        # LLM 강화 시도
        if SPOON_AVAILABLE and os.getenv("OPENAI_API_KEY"):
            events_data = events_to_dict(request.events)
            metrics_result = await metrics_tool.execute(events=events_data)
            if metrics_result.success:
                result = await enhance_with_llm(metrics_result.data, result)

        return AnalysisResult(**result)

    except Exception as e:
        print(f"Analysis failed: {e}")
        return AnalysisResult(**get_default_result())


@app.post("/analyze/graph", response_model=GraphAnalysisResult)
async def analyze_session_with_graph(request: AnalyzeRequest):
    """
    Graph 기반 세션 분석 (해커톤 보너스)

    SpoonOS Graph + Agent 패턴을 활용한 심층 분석:
    - 다단계 파이프라인 (6개 노드)
    - 병렬 패턴 분석
    - LLM 기반 인사이트 생성
    - 실행 메타데이터 포함
    - language 파라미터로 응답 언어 설정 (ko/en)
    """
    try:
        events_data = events_to_dict(request.events)
        language = request.language if request.language else "ko"
        result = await graph_analyzer.analyze(request.sessionId, events_data, language)

        return GraphAnalysisResult(**result)

    except Exception as e:
        print(f"Graph analysis failed: {e}")
        is_english = request.language and request.language.lower() == "en"
        return GraphAnalysisResult(
            success=False,
            style="Balanced Collaborator",
            styleDescription="A style that collaborates with AI in a balanced manner." if is_english else "AI와 균형 있게 협업하는 스타일입니다.",
            tradeoff="Balanced approach" if is_english else "균형 잡힌 접근",
            relativeStyles={
                "AI-Driven Executor": 0.25,
                "AI-Assisted Thinker": 0.25,
                "AI Checker": 0.25,
                "Balanced Collaborator": 0.25
            },
            strengths=["Balanced collaboration", "Flexible response to situations"] if is_english else ["균형 잡힌 협업", "상황별 유연한 대응"],
            cautions=["Extreme time pressure", "Very simple tasks"] if is_english else ["극단적 시간 압박", "매우 단순한 작업"],
            aiUsageFrequency="medium",
            avgPromptInterval="medium",
            savedTimeMinutes=30,
            refinementRate="medium",
            decisionEventFrequency="medium",
            graphExecution={"error": str(e)}
        )


if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8000))
    uvicorn.run(app, host="0.0.0.0", port=port)
