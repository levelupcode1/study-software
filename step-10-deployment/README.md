# 10단계: 배포 및 운영 (Docker, CI/CD)

## 🎯 학습 목표

이 단계에서는 프로덕션 환경에서의 배포와 운영에 대해 학습합니다. Docker 컨테이너화, CI/CD 파이프라인 구축, 그리고 클라우드 환경 배포를 다룹니다.

## 📚 학습 내용

### 1. Docker 컨테이너화
- Dockerfile 작성
- 멀티 스테이지 빌드
- Docker Compose를 활용한 로컬 개발 환경
- 이미지 최적화

### 2. CI/CD 파이프라인
- GitHub Actions 설정
- 자동화된 테스트와 빌드
- 배포 자동화
- 환경별 설정 관리

### 3. 클라우드 배포
- AWS/GCP/Azure 배포
- 컨테이너 오케스트레이션 (Kubernetes)
- 로드 밸런싱과 스케일링
- 모니터링과 로깅

### 4. 운영 환경 설정
- 환경별 설정 분리
- 시크릿 관리
- 로그 관리
- 백업과 복구

## 🛠️ 실습 예제

### 예제 1: Dockerfile
```dockerfile
# 멀티 스테이지 빌드
FROM gradle:8.5-jdk17 AS builder

WORKDIR /app
COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY src ./src

RUN gradle build --no-daemon

# 런타임 이미지
FROM openjdk:17-jre-slim

WORKDIR /app

# 애플리케이션 사용자 생성
RUN addgroup --system spring && adduser --system spring --ingroup spring

# JAR 파일 복사
COPY --from=builder /app/build/libs/*.jar app.jar

# 권한 설정
RUN chown spring:spring app.jar
USER spring:spring

# 헬스 체크
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 포트 노출
EXPOSE 8080

# JVM 옵션과 애플리케이션 실행
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "app.jar"]
```

### 예제 2: Docker Compose
```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/blogdb
      - SPRING_DATASOURCE_USERNAME=bloguser
      - SPRING_DATASOURCE_PASSWORD=blogpass
      - SPRING_REDIS_HOST=redis
    depends_on:
      - mysql
      - redis
    networks:
      - blog-network

  mysql:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=rootpass
      - MYSQL_DATABASE=blogdb
      - MYSQL_USER=bloguser
      - MYSQL_PASSWORD=blogpass
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - blog-network

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - blog-network

  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
    depends_on:
      - app
    networks:
      - blog-network

volumes:
  mysql_data:
  redis_data:

networks:
  blog-network:
    driver: bridge
```

### 예제 3: GitHub Actions CI/CD
```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      mysql:
        image: mysql:8.0
        env:
          MYSQL_ROOT_PASSWORD: root
          MYSQL_DATABASE: testdb
        ports:
          - 3306:3306
        options: --health-cmd="mysqladmin ping" --health-interval=10s --health-timeout=5s --health-retries=3
      
      redis:
        image: redis:7-alpine
        ports:
          - 6379:6379
        options: --health-cmd="redis-cli ping" --health-interval=10s --health-timeout=5s --health-retries=3

    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Cache Gradle packages
      uses: actions/cache@v3
      with:
        path: |
          ~/.gradle/caches
          ~/.gradle/wrapper
        key: ${{ runner.os }}-gradle-${{ hashFiles('**/*.gradle*', '**/gradle-wrapper.properties') }}
        restore-keys: |
          ${{ runner.os }}-gradle-
    
    - name: Run tests
      run: ./gradlew test
      env:
        SPRING_PROFILES_ACTIVE: test
        SPRING_DATASOURCE_URL: jdbc:mysql://localhost:3306/testdb
        SPRING_DATASOURCE_USERNAME: root
        SPRING_DATASOURCE_PASSWORD: root
        SPRING_REDIS_HOST: localhost
    
    - name: Generate test report
      uses: dorny/test-reporter@v1
      if: success() || failure()
      with:
        name: Gradle Tests
        path: build/test-results/test/*.xml
        reporter: java-junit

  build:
    needs: test
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Set up JDK 17
      uses: actions/setup-java@v4
      with:
        java-version: '17'
        distribution: 'temurin'
    
    - name: Build application
      run: ./gradlew build -x test
    
    - name: Log in to Container Registry
      uses: docker/login-action@v3
      with:
        registry: ${{ env.REGISTRY }}
        username: ${{ github.actor }}
        password: ${{ secrets.GITHUB_TOKEN }}
    
    - name: Extract metadata
      id: meta
      uses: docker/metadata-action@v5
      with:
        images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}
        tags: |
          type=ref,event=branch
          type=ref,event=pr
          type=sha,prefix={{branch}}-
          type=raw,value=latest,enable={{is_default_branch}}
    
    - name: Build and push Docker image
      uses: docker/build-push-action@v5
      with:
        context: .
        push: true
        tags: ${{ steps.meta.outputs.tags }}
        labels: ${{ steps.meta.outputs.labels }}

  deploy:
    needs: build
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    
    steps:
    - uses: actions/checkout@v4
    
    - name: Deploy to production
      run: |
        echo "Deploying to production..."
        # 실제 배포 스크립트 실행
        # kubectl apply -f k8s/
        # 또는 AWS/GCP 배포 명령어
```

### 예제 4: Kubernetes 배포 설정
```yaml
# k8s/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: blog-app
  labels:
    app: blog-app
spec:
  replicas: 3
  selector:
    matchLabels:
      app: blog-app
  template:
    metadata:
      labels:
        app: blog-app
    spec:
      containers:
      - name: blog-app
        image: ghcr.io/username/blog-app:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: blog-secrets
              key: database-url
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: blog-secrets
              key: database-username
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: blog-secrets
              key: database-password
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5

---
apiVersion: v1
kind: Service
metadata:
  name: blog-app-service
spec:
  selector:
    app: blog-app
  ports:
  - protocol: TCP
    port: 80
    targetPort: 8080
  type: LoadBalancer

---
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: blog-app-ingress
  annotations:
    nginx.ingress.kubernetes.io/rewrite-target: /
spec:
  rules:
  - host: blog.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: blog-app-service
            port:
              number: 80
```

### 예제 5: 환경별 설정
```yaml
# application-prod.yml
spring:
  datasource:
    url: ${DATABASE_URL:jdbc:mysql://localhost:3306/blogdb}
    username: ${DATABASE_USERNAME:bloguser}
    password: ${DATABASE_PASSWORD:blogpass}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
  
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: false

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when-authorized

logging:
  level:
    com.example.deployment: INFO
    org.springframework: WARN
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: /var/log/blog-app/application.log
```

## 🚀 실습 프로젝트: 배포 시스템 구축

### 1. 프로젝트 구조
```
step-10-deployment/
├── Dockerfile
├── docker-compose.yml
├── .github/
│   └── workflows/
│       └── ci-cd.yml
├── k8s/
│   ├── deployment.yaml
│   ├── service.yaml
│   └── ingress.yaml
├── scripts/
│   ├── deploy.sh
│   └── backup.sh
└── src/main/resources/
    ├── application-prod.yml
    └── application-docker.yml
```

## 📝 과제

1. **Docker 컨테이너화**
   - 멀티 스테이지 빌드를 사용한 Dockerfile을 작성해보세요
   - Docker Compose를 사용한 로컬 개발 환경을 구축해보세요

2. **CI/CD 파이프라인**
   - GitHub Actions를 사용한 CI/CD 파이프라인을 구축해보세요
   - 자동화된 테스트와 배포를 구현해보세요

3. **클라우드 배포**
   - Kubernetes를 사용한 배포를 구현해보세요
   - 로드 밸런싱과 스케일링을 설정해보세요

4. **운영 환경 설정**
   - 환경별 설정을 분리해보세요
   - 시크릿 관리와 로그 관리를 구현해보세요

## 🔍 학습 체크리스트

- [ ] Dockerfile을 작성하고 이미지를 빌드할 수 있는가?
- [ ] Docker Compose를 사용한 로컬 개발 환경을 구축할 수 있는가?
- [ ] GitHub Actions를 사용한 CI/CD 파이프라인을 구축할 수 있는가?
- [ ] Kubernetes를 사용한 배포를 구현할 수 있는가?
- [ ] 환경별 설정을 분리할 수 있는가?
- [ ] 시크릿 관리와 보안을 적용할 수 있는가?
- [ ] 모니터링과 로깅을 설정할 수 있는가?

## 📖 추가 학습 자료

- [Docker 공식 문서](https://docs.docker.com/)
- [Kubernetes 공식 문서](https://kubernetes.io/docs/)
- [GitHub Actions 가이드](https://docs.github.com/en/actions)

---

**🎉 축하합니다! 스프링 기반 코틀린 학습 커리큘럼을 모두 완료했습니다!**

이제 여러분은 스프링 부트와 코틀린을 사용하여 완전한 웹 애플리케이션을 개발하고 배포할 수 있는 능력을 갖추게 되었습니다. 앞으로도 지속적인 학습과 실습을 통해 더욱 발전해 나가시기 바랍니다!
