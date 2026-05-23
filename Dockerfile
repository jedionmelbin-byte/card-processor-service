# Etapa de build
FROM maven:3.8.3-amazoncorretto-17 AS maven_build

ARG AZURE_TOKEN
ENV AZURE_DEVOPS_EXT_PAT=$AZURE_TOKEN


WORKDIR /app

COPY pom.xml ./
# Para optimizar cache descargamos dependencias primero
RUN mvn -q -e -B dependency:go-offline

# Ahora copiamos el resto del proyecto
COPY . .

# Build real: siempre genera un nuevo JAR
RUN mvn clean package -DskipTests

# Etapa final (runtime)
FROM amazoncorretto:17-alpine-jdk
WORKDIR /opt

COPY --from=maven_build /app/target/*-SNAPSHOT.jar app.jar

EXPOSE 9191

ENTRYPOINT ["sh","-c","exec java $JAVA_OPTS -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE} -jar app.jar"]

