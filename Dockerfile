# Uso l'immagine Maven con JDK 21 per compilare il progetto
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copio solo il pom.xml per scaricare le dipendenze (così se non cambiano le dipendenze, Docker usa la cache)
COPY pom.xml .
RUN mvn -q -e -B dependency:go-offline

# Copio tutto il codice sorgente e compilo saltando i test per fare prima
COPY src ./src
RUN mvn -q -e -B clean package -DskipTests

# Uso un'immagine JRE Alpine super leggera per l'esecuzione finale
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copio solo il file .jar compilato dalla fase precedente
COPY --from=build /app/target/*.jar app.jar

# Espongo la porta 8080 (quella di Spring Boot)
ENV PORT=8080
EXPOSE 8080

# Comando per avviare l'applicazione
ENTRYPOINT ["java", "-jar", "app.jar"]