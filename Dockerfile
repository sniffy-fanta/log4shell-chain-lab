FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.gradle sh gradlew --no-daemon --max-workers=2 bootJar && mkdir /jars && for module in public-web public-data-api admin-web; do cp "$module"/build/libs/*.jar /jars/$module.jar && jar tf /jars/$module.jar | grep -Fx BOOT-INF/lib/log4j-core-2.26.1.jar || exit 1; done
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /jars/ .
RUN mkdir uploads && chown 10001 uploads
USER 10001
ENTRYPOINT ["sh","-ec","if [ -f /run/local/password ]; then export DB_PASSWORD=$(cat /run/local/password); fi; if [ -f /run/local/key ]; then export ADMIN_AES_KEY=$(cat /run/local/key); fi; exec java -jar $MODULE.jar"]
