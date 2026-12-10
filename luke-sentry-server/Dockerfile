# 先在仓库根目录构建：mvn -pl luke-sentry-server -am package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/luke-sentry-server.jar /app/luke-sentry-server.jar
ENV JAVA_OPTS="-Xms512m -Xmx1g"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/luke-sentry-server.jar"]
