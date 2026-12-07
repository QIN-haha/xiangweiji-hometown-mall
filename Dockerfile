# 乡味集后端镜像：多阶段构建，先编译 Maven 多模块工程，再生成精简运行镜像
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /build
COPY pom.xml .
COPY mall-common/pom.xml mall-common/
COPY mall-domain/pom.xml mall-domain/
COPY mall-service/pom.xml mall-service/
COPY mall-web/pom.xml mall-web/
RUN mvn -B -q dependency:go-offline || true
COPY mall-common mall-common
COPY mall-domain mall-domain
COPY mall-service mall-service
COPY mall-web mall-web
RUN mvn -B -q clean package -DskipTests

FROM eclipse-temurin:8-jre
WORKDIR /app
ENV TZ=Asia/Shanghai
COPY --from=build /build/mall-web/target/hometown-mall.jar app.jar
RUN mkdir -p /app/logs /app/uploads
EXPOSE 8080
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "/app/app.jar"]

