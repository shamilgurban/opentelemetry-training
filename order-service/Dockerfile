ARG BUILD_HOME=/gradle-ecommerce
FROM gradle:jdk17 as builder
ARG BUILD_HOME
ENV APP_HOME=$BUILD_HOME
WORKDIR $APP_HOME

COPY --chown=gradle:gradle build.gradle settings.gradle $APP_HOME/
COPY --chown=gradle:gradle src $APP_HOME/src
RUN gradle --no-daemon build -x test

FROM eclipse-temurin:17-jdk as prod
ARG BUILD_HOME
ENV APP_HOME=$BUILD_HOME
COPY --from=builder $APP_HOME/build/libs/app.jar app.jar
COPY --from=builder $APP_HOME/build/agent/opentelemetry-javaagent.jar /opentelemetry-javaagent.jar
ENTRYPOINT java -javaagent:/opentelemetry-javaagent.jar -jar /app.jar