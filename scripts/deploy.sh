#!/bin/bash

# ================================
# C3 Backend - EC2 Deploy Script
# 이 파일을 EC2 ~/deploy.sh에 복사해주세요
# ================================

set -e  # 에러 발생 시 스크립트 중단

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 로그 함수
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# ================================
# 설정
# ================================
DOCKER_USERNAME="mint1028"
BACKEND_IMAGE="${DOCKER_USERNAME}/c3-backend:latest"
SPOON_IMAGE="${DOCKER_USERNAME}/c3-spoon:latest"
APP_DIR="$HOME/c3"
COMPOSE_FILE="${APP_DIR}/docker-compose.yml"

# ================================
# 사전 체크
# ================================
log_info "Deployment started at $(date)"

# docker-compose.yml 존재 확인
if [ ! -f "$COMPOSE_FILE" ]; then
    log_error "docker-compose.yml not found at ${COMPOSE_FILE}"
    log_info "Please copy docker-compose.yml to ${APP_DIR}"
    exit 1
fi

# .env 파일 확인
if [ ! -f "${APP_DIR}/.env" ]; then
    log_warn ".env file not found. Using default environment variables."
fi

cd "$APP_DIR"

# ================================
# Docker 이미지 Pull
# ================================
log_info "Pulling latest Docker images..."

docker pull "$BACKEND_IMAGE"
docker pull "$SPOON_IMAGE"

# ================================
# 기존 컨테이너 중지
# ================================
log_info "Stopping existing containers..."

docker-compose down --remove-orphans || true

# ================================
# 새 컨테이너 시작
# ================================
log_info "Starting new containers..."

docker-compose up -d

# ================================
# Health Check 대기
# ================================
log_info "Waiting for services to be healthy..."

# 최대 120초 대기
MAX_WAIT=120
WAIT_INTERVAL=5
ELAPSED=0

while [ $ELAPSED -lt $MAX_WAIT ]; do
    # spoon-service 체크
    SPOON_HEALTH=$(docker inspect --format='{{.State.Health.Status}}' c3-spoon-service 2>/dev/null || echo "starting")

    # backend 체크
    BACKEND_HEALTH=$(docker inspect --format='{{.State.Health.Status}}' c3-backend 2>/dev/null || echo "starting")

    log_info "Health status - Backend: ${BACKEND_HEALTH}, Spoon: ${SPOON_HEALTH}"

    if [ "$SPOON_HEALTH" = "healthy" ] && [ "$BACKEND_HEALTH" = "healthy" ]; then
        log_info "All services are healthy!"
        break
    fi

    sleep $WAIT_INTERVAL
    ELAPSED=$((ELAPSED + WAIT_INTERVAL))
done

if [ $ELAPSED -ge $MAX_WAIT ]; then
    log_warn "Health check timeout. Services may still be starting..."
fi

# ================================
# 상태 확인
# ================================
log_info "Container status:"
docker-compose ps

# ================================
# 오래된 이미지 정리
# ================================
log_info "Cleaning up old images..."
docker image prune -f

# ================================
# 완료
# ================================
log_info "Deployment completed at $(date)"

# 간단한 API 테스트
log_info "Testing API endpoints..."

sleep 5

# Backend health check
if curl -s -f http://localhost:8080/actuator/health > /dev/null 2>&1; then
    log_info "Backend API: OK"
else
    log_warn "Backend API: Not responding yet"
fi

# Spoon service health check
if curl -s -f http://localhost:8000/health > /dev/null 2>&1; then
    log_info "Spoon Service API: OK"
else
    log_warn "Spoon Service API: Not responding yet"
fi

echo ""
log_info "=========================================="
log_info "Deployment Summary"
log_info "=========================================="
log_info "Backend URL: http://localhost:8080"
log_info "Spoon Service URL: http://localhost:8000"
log_info "Swagger UI: http://localhost:8080/swagger-ui.html"
log_info "=========================================="
