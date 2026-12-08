# 后端镜像：多阶段构建，先把依赖打进缓存层，再编译（JDK 21）
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY hometown-common/pom.xml hometown-common/
COPY hometown-domain/pom.xml hometown-domain/
COPY hometown-dao/pom.xml hometown-dao/
COPY hometown-service/pom.xml hometown-service/
COPY hometown-web/pom.xml hometown-web/
RUN mvn -B -q dependency:go-offline
COPY . .
RUN mvn -B -q clean package -DskipTests

# 运行镜像：只保留 JRE 与可执行 jar
FROM eclipse-temurin:21-jre
WORKDIR /app
ENV TZ=Asia/Shanghai \
    JAVA_OPTS="-Xms256m -Xmx512m -Dfile.encoding=UTF-8"
COPY --from=build /build/hometown-web/target/hometown-trade.jar /app/app.jar
RUN mkdir -p /app/logs /app/upload
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar --spring.profiles.active=prod"]