# API en un contenedor (Vercel u otro servicio). Las claves llegan como variables de entorno, nunca en la imagen.
FROM eclipse-temurin:26-jdk AS compilacion
WORKDIR /codigo
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN sh mvnw -q -B dependency:go-offline
COPY src src
RUN sh mvnw -q -B package -DskipTests \
    && cp target/global-*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --destination extraido

FROM eclipse-temurin:26-jre
WORKDIR /app
RUN useradd --system --no-create-home portal && chown portal /app
USER portal
COPY --from=compilacion --chown=portal /codigo/extraido/lib lib
COPY --from=compilacion --chown=portal /codigo/extraido/app.jar app.jar

# Sin caché de arranque (AOT): en Vercel la JVM falla al cargarlo y la API no inicia.

# Sin Supabase Storage no arranca: los archivos del contenedor se pierden al apagarse.
ENV PORT=8080 ALMACEN_SUPABASE_OBLIGATORIO=true
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:MaxRAMPercentage=60", "-jar", "app.jar"]
