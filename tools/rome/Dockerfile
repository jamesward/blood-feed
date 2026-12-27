FROM eclipse-temurin:21-jdk
WORKDIR /app
ADD https://maven-central.storage-download.googleapis.com/maven2/com/rometools/rome/2.1.2/rome-2.1.2.jar lib/
ADD https://maven-central.storage-download.googleapis.com/maven2/com/rometools/rome-utils/2.1.2/rome-utils-2.1.2.jar lib/
ADD https://maven-central.storage-download.googleapis.com/maven2/org/jdom/jdom2/2.0.6.1/jdom2-2.0.6.1.jar lib/
ADD https://maven-central.storage-download.googleapis.com/maven2/org/slf4j/slf4j-api/2.0.16/slf4j-api-2.0.16.jar lib/
ADD https://maven-central.storage-download.googleapis.com/maven2/org/jsoup/jsoup/1.24.1/jsoup-1.24.1.jar lib/
COPY Main.java Main.java
COPY corpus corpus
ENTRYPOINT ["java", "-cp", "lib/*", "Main.java", "corpus"]
