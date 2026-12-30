FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY *.java ./
RUN javac *.java
ENTRYPOINT ["java", "Main"]
CMD ["5"]
