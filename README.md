# C3 Backend - AI Collaboration Style Analyzer

> **SpoonOS 해커톤 프로젝트** - AI 협업 스타일 분석 서비스

사용자의 AI 도구 사용 패턴을 분석하여 4가지 협업 스타일로 분류하고, 개인화된 인사이트를 제공하는 서비스입니다.

## 🎯 프로젝트 개요

### 4가지 AI 협업 스타일

| 스타일 | 설명 |
|--------|------|
| **AI-Driven Executor** | AI에 크게 의존하며 빠른 결정을 내리는 스타일 |
| **AI-Assisted Thinker** | AI를 참고하되 신중하게 판단하는 스타일 |
| **AI Checker** | AI를 검증 도구로 활용하는 스타일 |
| **Balanced Collaborator** | AI와 균형 있게 협업하는 스타일 |

## 🛠 기술 스택

| Layer | Technology |
|-------|------------|
| **Backend** | Spring Boot 3, JPA, MySQL 8 |
| **AI Engine** | SpoonOS (Python), LangGraph |
| **Infra** | AWS EC2, Docker, Flyway |
| **Frontend** | Chrome Extension, React (Vercel) |

## 📁 프로젝트 구조

```
C3_backend/
├── src/main/java/com/example/c3/
│   ├── domain/
│   │   ├── session/          # 세션 및 분석 도메인
│   │   ├── share/            # 공유 링크 도메인
│   │   ├── aicollaboration/  # AI 협업 타입 콘텐츠
│   │   └── survey/           # 설문조사
│   └── global/               # 공통 설정, 예외 처리
├── spoon-service/            # SpoonOS Python 서비스
│   ├── main.py
│   ├── tools/                # Custom Tools
│   ├── graph/                # Graph + Agent
│   └── TOOL_DESIGN.md
└── src/main/resources/
    ├── application.yml
    └── db/migration/         # Flyway 마이그레이션
```

## 🚀 SpoonOS 기술 활용

### 필수 요건 충족

| 요구사항 | 상태 | 구현 내용 |
|---------|:----:|----------|
| **spoon_ai/llm** 사용 | ✅ | `SpoonAgent`, `LLMConfig` |
| **spoon_ai/tools** 패턴 | ✅ | `BaseTool` 상속, 커스텀 툴 2개 |

### 보너스 요건 충족

| 요구사항 | 상태 | 구현 내용 |
|---------|:----:|----------|
| **Graph + Agent** | ✅ | `StateGraph` 기반 6단계 분석 파이프라인 |

### Custom Tools

```python
# CollaborationAnalyzerTool - 협업 스타일 분석
class CollaborationAnalyzerTool(BaseTool):
    name = "collaboration_analyzer"

# SessionMetricsTool - 세션 메트릭 추출
class SessionMetricsTool(BaseTool):
    name = "session_metrics"
```

### Graph Pipeline

```
START → extract_metrics → analyze_patterns → behavior_scoring
     → llm_analysis → determine_style → generate_report → END
```

## 🔧 실행 방법

### 1. 환경 변수 설정

```bash
# .env 파일 생성
cp .env.example .env
```

`.env` 파일 수정:
```env
# Database Configuration
DB_HOST=your-db-host.rds.amazonaws.com
DB_PORT=3306
DB_NAME=c3_database
DB_USERNAME=admin
DB_PASSWORD=your-secure-password

# OpenAI API Key (for SpoonOS)
OPENAI_API_KEY=sk-your-openai-api-key

# SpoonOS Service URL (for local development)
SPOON_SERVICE_URL=http://localhost:8000
```

### 2. Spring Boot 실행

```bash
./gradlew bootRun
```

### 3. SpoonOS 서비스 실행

```bash
cd spoon-service

# 가상환경 생성 (Python 3.12+)
python -m venv venv
source venv/bin/activate  # Windows: venv\Scripts\activate

# 의존성 설치
pip install -r requirements.txt

# 실행
python main.py
```

서버가 `http://localhost:8000`에서 실행됩니다.

### 4. Docker Compose 실행 (권장)

```bash
# 환경변수 설정 후
docker-compose up -d
```

Docker Compose로 실행 시:
- **backend**: `http://localhost:8080`
- **spoon-service**: `http://localhost:8000`

## 📡 API 엔드포인트

### 세션 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/session/start` | 세션 시작 |
| POST | `/api/session/observe` | 행동 관찰 데이터 전송 |
| POST | `/api/session/analyze` | 분석 실행 |
| GET | `/api/session/result/{sessionId}` | 분석 결과 조회 |
| GET | `/api/session/graph/{sessionId}` | 그래프 분석 결과 조회 |

### 공유 API

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/share` | 공유 링크 생성 |
| GET | `/api/share/{token}` | 공유된 결과 조회 |
| DELETE | `/api/share/{token}` | 공유 링크 삭제 |

### SpoonOS API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/health` | 서비스 상태 확인 |
| GET | `/tools` | 사용 가능한 Tools 조회 |
| POST | `/analyze` | 세션 분석 (기본) |
| POST | `/analyze/graph` | 그래프 기반 분석 |

### Swagger UI

```
http://localhost:8080/swagger-ui.html
```

## 📊 분석 메트릭

| 메트릭 | 설명 |
|--------|------|
| `totalPrompts` | 총 AI 프롬프트 수 |
| `avgPromptInterval` | 평균 프롬프트 간격 (초) |
| `refinementLoops` | 수정/재질문 반복 횟수 |
| `decisionBoundaries` | 의사결정 경계 이벤트 수 |
| `eventTypeDistribution` | 이벤트 타입별 분포 |

## 🔗 관련 링크

- **Frontend**: https://handofff.vercel.app
- **API Docs**: https://soloj.store/swagger-ui.html
- **SpoonOS Docs**: https://xspoonai.github.io/docs

## 📄 라이선스

This project is licensed under the MIT License.
