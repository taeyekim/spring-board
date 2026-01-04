# ============================================
# 🐳 Spring Boot Backend Dockerfile
# ============================================

# ============================================
# 📦 Stage 1: 빌드 단계
# ============================================
# JDK만 있는 이미지 사용 (Gradle은 gradlew가 알아서 다운로드)
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

# Gradle Wrapper 복사 (먼저 복사해서 캐시 활용)
COPY gradlew ./
COPY gradle ./gradle

# 실행 권한 부여
RUN chmod +x gradlew

# 빌드 설정 파일 복사
COPY build.gradle settings.gradle ./

# 소스코드 복사
COPY src ./src

# Gradle Wrapper로 빌드 (프로젝트에 설정된 Gradle 버전 사용)
RUN ./gradlew build -x test --no-daemon


# ============================================
# 🚀 Stage 2: 실행 단계
# ============================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=build /app/build/libs/app.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]