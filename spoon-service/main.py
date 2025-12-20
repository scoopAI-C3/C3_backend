"""
C3 AI Collaboration Analyzer - SpoonOS Integration
Spoon의 통합 프로토콜 레이어를 통해 LLM을 호출하여 AI 협업 스타일 분석

Custom Tools:
- CollaborationAnalyzerTool: AI 협업 스타일 분석
- SessionMetricsTool: 세션 메트릭 추출
"""

import os
import json
from typing import Optional
from dotenv import load_dotenv
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel

# Load environment variables
load_dotenv()

# Custom Tools
from tools import CollaborationAnalyzerTool, SessionMetricsTool

# SpoonOS imports
try:
    from spoon_ai import SpoonAgent
    from spoon_ai.llm import LLMConfig
    SPOON_AVAILABLE = True
except ImportError:
    SPOON_AVAILABLE = False
    print("Warning: spoon-ai-sdk not installed. Using fallback mode.")

app = FastAPI(
    title="C3 SpoonOS Analyzer",
    description="AI 협업 스타일 분석 서비스 (SpoonOS 통합, Custom Tools 지원)",
    version="1.1.0"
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


# Request/Response Models
class SessionEvent(BaseModel):
    eventType: str
    promptCount: Optional[int] = None
    avgPromptInterval: Optional[float] = None
    avgPromptLength: Optional[float] = None
    refinementLoop: Optional[int] = None


class AnalyzeRequest(BaseModel):
    sessionId: str
    events: list[SessionEvent]


class AnalysisResult(BaseModel):
    style: str
    styleDescription: str
    aiUsageFrequency: str
    avgPromptInterval: str
    savedTimeMinutes: int
    tradeoff: str
    relativeStyles: dict


# System prompt for AI collaboration analysis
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


def get_tools_for_agent() -> list[dict]:
    """Get tool definitions for SpoonAgent"""
    return [
        collaboration_tool.to_openai_function(),
        metrics_tool.to_openai_function()
    ]


async def execute_tool(tool_name: str, arguments: dict) -> dict:
    """Execute a tool by name with given arguments"""
    tools = {
        "collaboration_analyzer": collaboration_tool,
        "session_metrics": metrics_tool
    }

    tool = tools.get(tool_name)
    if not tool:
        return {"error": f"Unknown tool: {tool_name}"}

    result = await tool.execute(**arguments)
    return result.data if result.success else {"error": result.error}


def build_analysis_prompt(session_id: str, events: list[SessionEvent]) -> str:
    """분석용 프롬프트 생성"""
    events_data = [
        {
            "eventType": e.eventType,
            "promptCount": e.promptCount,
            "avgPromptInterval": e.avgPromptInterval,
            "avgPromptLength": e.avgPromptLength,
            "refinementLoop": e.refinementLoop
        }
        for e in events
    ]

    return f"""Analyze the following AI collaboration session using the available tools.

Session ID: {session_id}
Events Data: {json.dumps(events_data, ensure_ascii=False)}

Steps:
1. First, use the session_metrics tool to extract metrics from the events
2. Then, use the collaboration_analyzer tool with the extracted metrics
3. Finally, provide the complete analysis in JSON format"""


async def analyze_with_spoon_and_tools(prompt: str, events: list[SessionEvent]) -> dict:
    """SpoonOS를 통한 LLM 분석 (with custom tools)"""
    if not SPOON_AVAILABLE:
        raise Exception("SpoonOS SDK not available")

    # Extract metrics first using our tool
    events_data = [
        {
            "eventType": e.eventType,
            "promptCount": e.promptCount,
            "avgPromptInterval": e.avgPromptInterval,
            "avgPromptLength": e.avgPromptLength,
            "refinementLoop": e.refinementLoop
        }
        for e in events
    ]

    metrics_result = await metrics_tool.execute(events=events_data)
    if not metrics_result.success:
        raise Exception(f"Metrics extraction failed: {metrics_result.error}")

    metrics = metrics_result.data

    # Analyze collaboration style using our tool
    analysis_result = await collaboration_tool.execute(
        total_prompts=metrics["total_prompts"],
        avg_prompt_interval=metrics["avg_prompt_interval"],
        decision_boundaries=metrics["decision_boundaries"],
        refinement_loops=metrics["refinement_loops"],
        avg_prompt_length=metrics.get("avg_prompt_length")
    )

    if not analysis_result.success:
        raise Exception(f"Analysis failed: {analysis_result.error}")

    # SpoonOS Agent for enhanced analysis with LLM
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

    # Enhance with LLM insights
    enhanced_prompt = f"""Based on the tool analysis results, provide the final assessment:

Tool Results:
- Metrics: {json.dumps(metrics, ensure_ascii=False)}
- Analysis: {json.dumps(analysis_result.data, ensure_ascii=False)}

Provide the final JSON response with any additional insights from the LLM."""

    try:
        response = await agent.run(enhanced_prompt)
        response_text = str(response)

        # Parse JSON from response
        json_start = response_text.find("{")
        json_end = response_text.rfind("}") + 1

        if json_start >= 0 and json_end > json_start:
            return json.loads(response_text[json_start:json_end])
    except Exception as e:
        print(f"LLM enhancement failed, using tool result: {e}")

    # Return tool result if LLM enhancement fails
    return analysis_result.data


async def fallback_analysis_with_tools(events: list[SessionEvent]) -> dict:
    """Custom tools를 사용한 폴백 분석 (LLM 없이)"""
    events_data = [
        {
            "eventType": e.eventType,
            "promptCount": e.promptCount,
            "avgPromptInterval": e.avgPromptInterval,
            "avgPromptLength": e.avgPromptLength,
            "refinementLoop": e.refinementLoop
        }
        for e in events
    ]

    # Step 1: Extract metrics
    metrics_result = await metrics_tool.execute(events=events_data)
    if not metrics_result.success:
        # Fallback to default values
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

    return analysis_result.data


@app.get("/health")
async def health_check():
    """헬스 체크"""
    return {
        "status": "healthy",
        "spoon_available": SPOON_AVAILABLE,
        "openai_configured": bool(os.getenv("OPENAI_API_KEY")),
        "tools": [collaboration_tool.name, metrics_tool.name]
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


@app.post("/analyze", response_model=AnalysisResult)
async def analyze_session(request: AnalyzeRequest):
    """
    SpoonOS + Custom Tools를 통한 세션 분석

    - Custom Tools (CollaborationAnalyzerTool, SessionMetricsTool) 사용
    - SpoonOS LLM으로 분석 강화
    - 실패 시 Custom Tools만 사용하여 폴백
    """
    try:
        if SPOON_AVAILABLE and os.getenv("OPENAI_API_KEY"):
            # SpoonOS + Custom Tools를 통한 분석
            prompt = build_analysis_prompt(request.sessionId, request.events)
            result = await analyze_with_spoon_and_tools(prompt, request.events)
            return AnalysisResult(**result)
        else:
            # 폴백: Custom Tools만 사용
            result = await fallback_analysis_with_tools(request.events)
            return AnalysisResult(**result)

    except Exception as e:
        print(f"Analysis failed: {e}, using fallback with tools")
        result = await fallback_analysis_with_tools(request.events)
        return AnalysisResult(**result)


if __name__ == "__main__":
    import uvicorn
    port = int(os.getenv("PORT", 8000))
    uvicorn.run(app, host="0.0.0.0", port=port)
