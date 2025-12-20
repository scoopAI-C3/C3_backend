"""
Base Tool Interface for C3 Custom Tools
spoon_ai/tools/base.py 패턴을 따르는 기본 클래스
"""

from abc import ABC, abstractmethod
from typing import Any, Optional
from pydantic import BaseModel, Field


class ToolParameter(BaseModel):
    """Tool parameter definition following OpenAI function calling spec"""
    name: str
    type: str
    description: str
    required: bool = True
    enum: Optional[list[str]] = None


class ToolResult(BaseModel):
    """Standardized tool execution result"""
    success: bool
    data: Any = None
    error: Optional[str] = None


class BaseTool(ABC):
    """
    Base class for all custom tools.
    spoon_ai/tools/base.py 패턴을 따름.

    모든 커스텀 툴은 이 클래스를 상속받아 구현해야 합니다.
    """

    name: str = "base_tool"
    description: str = "Base tool description"

    @property
    @abstractmethod
    def parameters(self) -> list[ToolParameter]:
        """Define tool parameters"""
        pass

    @abstractmethod
    async def execute(self, **kwargs) -> ToolResult:
        """Execute the tool with given parameters"""
        pass

    def to_openai_function(self) -> dict:
        """Convert tool to OpenAI function calling format"""
        properties = {}
        required = []

        for param in self.parameters:
            prop = {
                "type": param.type,
                "description": param.description
            }
            if param.enum:
                prop["enum"] = param.enum
            properties[param.name] = prop

            if param.required:
                required.append(param.name)

        return {
            "type": "function",
            "function": {
                "name": self.name,
                "description": self.description,
                "parameters": {
                    "type": "object",
                    "properties": properties,
                    "required": required
                }
            }
        }

    def __repr__(self) -> str:
        return f"<{self.__class__.__name__}(name={self.name})>"
