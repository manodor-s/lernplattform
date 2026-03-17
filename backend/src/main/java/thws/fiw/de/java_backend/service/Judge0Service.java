package thws.fiw.de.java_backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import thws.fiw.de.java_backend.model.SubmissionData;
import thws.fiw.de.java_backend.model.SubmissionResponse;
import thws.fiw.de.java_backend.model.Runtype;

@Service
public class Judge0Service {
    @Value("${judge0.api.endpoint}")
    private String apiEndpoint;

    @Value("${judge0.api.auth.user}")
    private String authUser;

    @Value("${judge0.api.auth.token}")
    private String authToken;

    @Value("${judge0.api.language_id}")
    private String language_id;

    @Value("${judge0.local.data_dir}")
    private String localDataDir;

    private final String junitCompile = "/usr/local/openjdk13/bin/javac -cp .:/usr/local/junit/junit-platform-console-standalone-1.9.3.jar ";
    private final String junitRun = "/usr/local/openjdk13/bin/java -jar /usr/local/junit/junit-platform-console-standalone-1.9.3.jar --classpath . --disable-banner --disable-ansi-colors --details=tree --select-class ";
    private final String javaCompile = "/usr/local/openjdk13/bin/javac ";
    private final String javaRun = "/usr/local/openjdk13/bin/java ";

    private Path localdataDirPath;

    private Runtype currentRuntype = Runtype.DEFAULT;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public Judge0Service(){};


    public SubmissionResponse runJunit(SubmissionData projectData){
        currentRuntype = Runtype.JUNIT;
        return submit(projectData);
    }

    public SubmissionResponse runDefault(SubmissionData projectData){
        currentRuntype = Runtype.DEFAULT;
        return submit(projectData);
    }
    private SubmissionResponse submit(SubmissionData projectData){
        String requestBody = buildRequestBody(projectData.getJsonNode());
        JsonNode response = makeAndSendRequest(requestBody);
        return new SubmissionResponse(response);
    }

    /**
     * Baut den JSON-Requestbody inklusive base64-kodiertem ZIP der additional_files.
     */
    private String buildRequestBody(JsonNode projectData){
        ObjectNode requestBody = mapper.createObjectNode();
        String requestBodyString = "";
        requestBody.put("source_code", "");
        requestBody.put("language_id", language_id);
        requestBody.put("additional_files", createZipFile(projectData));
        if(currentRuntype == Runtype.DEFAULT) requestBody.put("stdin", Base64.getEncoder().encodeToString(projectData.get("input").asText().getBytes()));
        try {requestBodyString = mapper.writeValueAsString(requestBody);} catch (JsonProcessingException e) {e.printStackTrace();}
        return requestBodyString;
    }

    private JsonNode makeAndSendRequest(String bodyString){
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(apiEndpoint+"/submissions/?base64_encoded=true&wait=true"))
            .header("Content-Type", "application/json")
            .header("X-Auth-Token", authToken)
            .header("X-Auth-User", authUser)
            .POST(HttpRequest.BodyPublishers.ofString(bodyString))
            .build();

        HttpResponse<String> responseString = null;
        JsonNode responseNode = null;
        boolean completed = false;
        while(!completed){
            try {
            responseString = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            completed = true;
            } catch (Exception e) {
                e.printStackTrace();
                completed = false;
            }
        }
        try {responseNode = mapper.readTree(responseString.body());} catch (JsonProcessingException e) {e.printStackTrace();}

        return responseNode;
    }

    private void writeFiles(JsonNode projectData) {
        String compileFile;
        String runFile;

        switch (currentRuntype) {
            case Runtype.JUNIT:
                compileFile = junitCompile;
                runFile = junitRun+projectData.get("main").asText();
                break;
            case Runtype.DEFAULT:
                compileFile = javaCompile;
                runFile = javaRun+projectData.get("main").asText();
                break;
            default:
                throw new RuntimeException("Angegebener Runtype "+currentRuntype+" existiert nicht");
        }

        Path localPath = getLocalDataDirPath();
        clearDataDir(localPath);

        Map<String, JsonNode> classesMap = new HashMap<>();
        ObjectNode classesNode = (ObjectNode) projectData.get("classes");
        classesNode.fields().forEachRemaining(entry -> classesMap.put(entry.getKey(), entry.getValue()));

        for (String className : classesMap.keySet()) {
            JsonNode javaClassCodeNode = classesNode.get(className);
            String javaClassCode = javaClassCodeNode.asText();
            Path javaClassFilePath = localPath.resolve(className + ".java");
            // hier werden alle .java dateien in den additional_files ordner gespeichert
            try {
                Files.writeString(javaClassFilePath, javaClassCode);
            } catch (IOException e) {
                throw new RuntimeException("Fehler beim Schreiben der Datei " + javaClassFilePath, e);
            }
            // hier werden alle java dateien an den compile Befehl angehängt
            compileFile += className+".java ";
        }
        try {
            // hier werden die run und compile befehle in den additional_files ordner gespeichert
            Files.writeString(localPath.resolve("compile"), compileFile);
            Files.writeString(localPath.resolve("run"), runFile);
        } catch (IOException e) {
            throw new RuntimeException("Fehler beim Schreiben der Datei run oder compile ", e);
        }
    }

    private void clearDataDir(Path dataDir){
        boolean completed = false;
        while(!completed){
            try {
                if (Files.exists(dataDir)) {
                    Files.list(dataDir).forEach(path -> {try {
                        Files.delete(path);
                    } catch (IOException e) {
                    }});
                } else {
                    Files.createDirectories(dataDir);
                }
                completed = true;
            } catch (Exception e) {
                completed = false;
            }
        }
    }

    private String createZipFile(JsonNode projectData){
        writeFiles(projectData);
        String base64encoded = "";
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {
            try (Stream<Path> files = Files.walk(getLocalDataDirPath())) {
                files.filter(Files::isRegularFile).forEach(path -> {
                    ZipEntry entry = new ZipEntry(getLocalDataDirPath().relativize(path).toString().replace("\\", "/"));
                    try {
                        zos.putNextEntry(entry);
                        Files.copy(path, zos);
                        zos.closeEntry();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
            zos.finish();
            base64encoded = Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e1) {

            e1.printStackTrace();
        }
        return base64encoded;
    }

    private Path getLocalDataDirPath() {
        if (localdataDirPath == null) {
            localdataDirPath = Path.of(localDataDir);
        }
        return localdataDirPath;
    }

    
}