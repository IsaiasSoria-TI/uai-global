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

# Arranca una vez sin base de datos y guarda un caché que reduce a menos de la mitad el arranque.
# Los valores son ficticios: solo existen en este paso y no abren ninguna conexión.
RUN DB_URL=jdbc:postgresql://localhost/x DB_USERNAME=x DB_PASSWORD=x \
    JWT_SECRET=solo-para-generar-el-cache-de-arranque \
    java -XX:+UseSerialGC -XX:AOTCacheOutput=app.aot -Dspring.context.exit=onRefresh \
    -Dspring.jpa.hibernate.ddl-auto=none \
    -Dspring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
    -Dspring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect \
    -jar app.jar

# Sin Supabase Storage no arranca: los archivos del contenedor se pierden al apagarse.
ENV PORT=8080 ALMACEN_SUPABASE_OBLIGATORIO=true
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-XX:MaxRAMPercentage=60", "-XX:AOTCache=app.aot", "-jar", "app.jar"]
