# Utiliser OpenJDK 17 comme image de base
FROM openjdk:17-jdk-slim

# Définir le répertoire de travail
WORKDIR /app

# Installer Maven
RUN apt-get update && apt-get install -y maven

# Copier les fichiers de configuration Maven
COPY pom.xml .
COPY mvnw .
COPY mvnw.cmd .
COPY .mvn .mvn

# Télécharger les dépendances Maven
RUN mvn dependency:go-offline -B

# Copier le code source
COPY src ./src

# Construire l'application
RUN mvn clean package -DskipTests

# Créer le répertoire pour les uploads
RUN mkdir -p /app/uploads

# Exposer le port
EXPOSE 8082

# Commande pour démarrer l'application
CMD ["java", "-jar", "target/backend-0.0.1-SNAPSHOT.jar"]
