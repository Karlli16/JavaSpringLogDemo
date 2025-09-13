#!/bin/bash

# Spring Boot Demo 部署脚本
# 支持本地Docker和Google Cloud部署

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 打印带颜色的消息
print_message() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 检查依赖
check_dependencies() {
    print_message "检查依赖..."
    
    if ! command -v docker &> /dev/null; then
        print_error "Docker 未安装，请先安装 Docker"
        exit 1
    fi
    
    if ! command -v docker-compose &> /dev/null; then
        print_error "Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi
    
    print_message "依赖检查通过"
}

# 本地部署
deploy_local() {
    print_message "开始本地部署..."
    
    # 停止现有容器
    print_message "停止现有容器..."
    docker-compose down
    
    # 构建并启动服务
    print_message "构建并启动服务..."
    docker-compose up --build -d
    
    # 等待服务启动
    print_message "等待服务启动..."
    sleep 30
    
    # 检查服务状态
    print_message "检查服务状态..."
    docker-compose ps
    
    # 检查应用健康状态
    print_message "检查应用健康状态..."
    for i in {1..10}; do
        if curl -f http://localhost:8080/actuator/health &> /dev/null; then
            print_message "应用启动成功！"
            print_message "访问地址: http://localhost:8080"
            print_message "API文档: http://localhost:8080/swagger-ui.html"
            return 0
        fi
        print_warning "等待应用启动... ($i/10)"
        sleep 10
    done
    
    print_error "应用启动失败，请检查日志: docker-compose logs app"
    exit 1
}

# Google Cloud部署
deploy_gcloud() {
    print_message "开始Google Cloud部署..."
    
    # 检查gcloud CLI
    if ! command -v gcloud &> /dev/null; then
        print_error "Google Cloud CLI 未安装，请先安装 gcloud"
        exit 1
    fi
    
    # 检查环境变量
    if [ -z "$GCP_PROJECT_ID" ]; then
        print_error "请设置环境变量 GCP_PROJECT_ID"
        exit 1
    fi
    
    if [ -z "$GCP_REGION" ]; then
        GCP_REGION="asia-southeast1"
        print_warning "使用默认区域: $GCP_REGION"
    fi
    
    # 设置项目
    print_message "设置Google Cloud项目: $GCP_PROJECT_ID"
    gcloud config set project $GCP_PROJECT_ID
    
    # 构建镜像
    print_message "构建Docker镜像..."
    docker build -t gcr.io/$GCP_PROJECT_ID/spring-boot-demo .
    
    # 推送镜像
    print_message "推送镜像到Google Container Registry..."
    docker push gcr.io/$GCP_PROJECT_ID/spring-boot-demo
    
    # 部署到Cloud Run
    print_message "部署到Cloud Run..."
    gcloud run deploy spring-boot-demo \
        --image gcr.io/$GCP_PROJECT_ID/spring-boot-demo \
        --platform managed \
        --region $GCP_REGION \
        --allow-unauthenticated \
        --port 8080 \
        --memory 1Gi \
        --cpu 1 \
        --max-instances 10 \
        --set-env-vars SPRING_PROFILES_ACTIVE=prod
    
    print_message "部署完成！"
    print_message "获取服务URL..."
    SERVICE_URL=$(gcloud run services describe spring-boot-demo --region=$GCP_REGION --format='value(status.url)')
    print_message "服务地址: $SERVICE_URL"
    print_message "API文档: $SERVICE_URL/swagger-ui.html"
}

# 显示帮助信息
show_help() {
    echo "Spring Boot Demo 部署脚本"
    echo ""
    echo "用法: $0 [选项]"
    echo ""
    echo "选项:"
    echo "  local     本地Docker部署"
    echo "  gcloud    Google Cloud部署"
    echo "  help      显示此帮助信息"
    echo ""
    echo "环境变量 (Google Cloud部署):"
    echo "  GCP_PROJECT_ID    Google Cloud项目ID (必需)"
    echo "  GCP_REGION        Google Cloud区域 (可选，默认: asia-southeast1)"
    echo ""
    echo "示例:"
    echo "  $0 local"
    echo "  GCP_PROJECT_ID=my-project $0 gcloud"
}

# 主函数
main() {
    case "${1:-help}" in
        "local")
            check_dependencies
            deploy_local
            ;;
        "gcloud")
            check_dependencies
            deploy_gcloud
            ;;
        "help"|"-h"|"--help")
            show_help
            ;;
        *)
            print_error "未知选项: $1"
            show_help
            exit 1
            ;;
    esac
}

# 运行主函数
main "$@"



