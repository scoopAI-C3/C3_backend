#!/bin/bash

# ================================
# C3 Backend - EC2 Initial Setup Script
# EC2 Ubuntu 서버에서 최초 1회 실행
# ================================

set -e

echo "=========================================="
echo "C3 Backend - EC2 Initial Setup"
echo "=========================================="

# ================================
# 1. 시스템 업데이트
# ================================
echo "[1/6] Updating system packages..."
sudo apt-get update
sudo apt-get upgrade -y

# ================================
# 2. Docker 설치
# ================================
echo "[2/6] Installing Docker..."

# 기존 Docker 제거
sudo apt-get remove -y docker docker-engine docker.io containerd runc || true

# 필수 패키지 설치
sudo apt-get install -y \
    ca-certificates \
    curl \
    gnupg \
    lsb-release

# Docker GPG 키 추가
sudo mkdir -p /etc/apt/keyrings
curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg

# Docker 레포지토리 추가
echo \
  "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
  $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

# Docker 설치
sudo apt-get update
sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

# Docker 권한 설정
sudo usermod -aG docker $USER

echo "Docker installed successfully!"

# ================================
# 3. Docker Compose 설치 (standalone)
# ================================
echo "[3/6] Installing Docker Compose..."

sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

echo "Docker Compose installed successfully!"

# ================================
# 4. 애플리케이션 디렉토리 생성
# ================================
echo "[4/6] Creating application directory..."

mkdir -p ~/c3
cd ~/c3

# ================================
# 5. docker-compose.yml 생성
# ================================
echo "[5/6] Creating docker-compose.yml..."

cat > docker-compose.yml << 'EOF'
version: '3.8'

services:
  # Spring Boot Backend
  backend:
    image: mint1028/c3-backend:latest
    container_name: c3-backend
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPOON_SERVICE_URL=http://spoon-service:8000
      - DB_HOST=${DB_HOST}
      - DB_PORT=${DB_PORT:-3306}
      - DB_NAME=${DB_NAME}
      - DB_USERNAME=${DB_USERNAME}
      - DB_PASSWORD=${DB_PASSWORD}
    depends_on:
      spoon-service:
        condition: service_healthy
    networks:
      - c3-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "wget", "--no-verbose", "--tries=1", "--spider", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 60s

  # Python SpoonOS Analyzer
  spoon-service:
    image: mint1028/c3-spoon:latest
    container_name: c3-spoon-service
    ports:
      - "8000:8000"
    environment:
      - OPENAI_API_KEY=${OPENAI_API_KEY}
      - PORT=8000
    networks:
      - c3-network
    restart: unless-stopped
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8000/health"]
      interval: 30s
      timeout: 10s
      retries: 3
      start_period: 30s

networks:
  c3-network:
    driver: bridge
EOF

echo "docker-compose.yml created!"

# ================================
# 6. .env 파일 템플릿 생성
# ================================
echo "[6/6] Creating .env template..."

cat > .env.example << 'EOF'
# Database Configuration
DB_HOST=your-db-host.rds.amazonaws.com
DB_PORT=3306
DB_NAME=c3_database
DB_USERNAME=admin
DB_PASSWORD=your-secure-password

# OpenAI API Key (for SpoonOS)
OPENAI_API_KEY=sk-your-openai-api-key
EOF

echo ""
echo "=========================================="
echo "Setup Complete!"
echo "=========================================="
echo ""
echo "Next steps:"
echo ""
echo "1. Create .env file:"
echo "   cp ~/c3/.env.example ~/c3/.env"
echo "   nano ~/c3/.env  # Edit with your values"
echo ""
echo "2. Copy deploy.sh to home directory:"
echo "   (This will be done by CI/CD or manually)"
echo ""
echo "3. Re-login to apply Docker group:"
echo "   exit"
echo "   (Then SSH back in)"
echo ""
echo "4. Test Docker:"
echo "   docker --version"
echo "   docker-compose --version"
echo ""
echo "=========================================="
