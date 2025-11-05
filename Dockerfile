FROM eclipse-temurin:17-jdk-alpine

RUN apk add --no-cache maven

WORKDIR /app

# Copia o arquivo pom.xml e baixa as dependências (cache layer)
COPY pom.xml .
RUN mvn dependency:go-offline -B || true

# Copia o código fonte
COPY src ./src

# Compila a aplicação
RUN mvn clean package -DskipTests

# Cria a imagem final menor
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Copia o JAR da aplicação
COPY --from=0 /app/target/*.jar app.jar

# Expõe a porta da aplicação
EXPOSE 8080

# Define variáveis de ambiente padrão
ENV JAVA_OPTS="-Xmx512m -Xms256m"

# Comando para executar a aplicação
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

