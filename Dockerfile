# Portal web (web/) com todas as aulas. Imagem de JDK (nao JRE): o portal compila os
# modulos das aulas e usa o depurador (JDI) na tela "codigo executando".

# 1) build do portal
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY web/pom.xml .
RUN mvn -q -B dependency:go-offline
COPY web/src ./src
RUN mvn -q -B -DskipTests package && cp target/portal-*.jar /build/portal.jar

# 2) execucao: o jar + o repositorio (pastas aulaX/, compiladas pelo portal em tempo de execucao)
FROM eclipse-temurin:21-jdk
WORKDIR /repo
COPY . /repo
RUN rm -rf /repo/web/src /repo/web/target
COPY --from=build /build/portal.jar /app/portal.jar

ENV PORTAL_RAIZ=/repo \
    PORTAL_RASTRO_JVM="-Xmx80m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=24m -XX:MaxMetaspaceSize=48m" \
    PORTAL_RASTRO_SIMULTANEOS=1 \
    SPRING_THYMELEAF_CACHE=true

EXPOSE 8080
# Memoria pensada para 512 MB (plano gratuito do Render): portal + uma JVM do rastreador.
ENTRYPOINT ["java", "-Xmx200m", "-Xss1m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", \
    "-XX:ReservedCodeCacheSize=48m", "-XX:MaxMetaspaceSize=128m", "-jar", "/app/portal.jar"]
