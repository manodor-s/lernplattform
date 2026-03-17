package thws.fiw.de.java_backend.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;


public class SubmissionData {
    private JsonNode additional_files;


    private SubmissionData(JsonNode additional_files){
        this.additional_files = additional_files;
    }

    public void addClass(String classname, String classcontent){
        additional_files = new SubmissionData.SDBuilder(additional_files).addClass(classname, classcontent).build().getJsonNode();
    }

    public JsonNode getJsonNode(){
        return additional_files;
    }

    public String getJsonString(){
        return additional_files.toString();
    }

    public void print(){
        System.out.println(additional_files.toString());
    }

    

    public static class SDBuilder {
        /**
        * Erstellt ein SubmissionData Objekt mit einer JsonNode mit der gegebenen Struktur:
        * {
        *   "main": "MainClassName",
        *   "input": "Eingabe als String",
        *   "classes": {
        *     "ClassName1": "Code1",
        *     "ClassName2": "Code2",
        *     ...
        *   }
        * }
        *
        * @throws Exception bei JSON-Verarbeitungsfehlern
        */
        private String main = "";
        private String input = "";
        private final Map<String, String> classmap = new HashMap<>();
        private ObjectNode additional_files = null;
        private boolean withoutImport = true;
        int mainclasscounter = 0;

        public SDBuilder() {}

        public SDBuilder(JsonNode jsonNodeImport){
            additional_files = (ObjectNode)jsonNodeImport;
            isValidStructure(additional_files);
            withoutImport = false;
        }

        public SDBuilder(String jsonStringImport){
            ObjectMapper mapper = new ObjectMapper();
            try {
                additional_files = (ObjectNode)mapper.readTree(jsonStringImport);
            } catch (JsonProcessingException e) {
                e.printStackTrace();
                throw new IllegalArgumentException("Der übergebene Json String ist Invalide:");
            }
            isValidStructure(additional_files);
            withoutImport = false;
        }

        public SDBuilder addMainClass(String classname, String classcontent){
            this.main = classname;
            addClass(classname, classcontent);
            return this;
        }

        public SDBuilder setInput(String input){
            this.input = input;
            return this;
        }

        public SDBuilder setMain(String main){
            this.main = main;
            return this;
        }

        public SDBuilder addClass(String classname, String classcontent) {
            if(withoutImport){
                if(classmap.containsKey(classname)) throw new IllegalArgumentException("Die angegebene Klasse existiert schon");
                classmap.put(classname, classcontent);
            }else{
                ObjectNode classesNode = (ObjectNode)additional_files.get("classes");
                if(classesNode.has(classname)) throw new IllegalArgumentException("Die angegebene Klasse existiert schon");
                classesNode.put(classname, classcontent);
                additional_files.set("classes", classesNode);
            }
            return this;
        }

        public SubmissionData build() {
            if(withoutImport){
                ObjectMapper mapper = new ObjectMapper();
                additional_files = mapper.createObjectNode();
                additional_files.put("main", main);
                additional_files.put("input", input);

                ObjectNode classesNode = mapper.createObjectNode();
                if (classmap != null) {
                    for (Map.Entry<String, String> entry : classmap.entrySet()) {
                        classesNode.put(entry.getKey(), entry.getValue());
                    }
                }
                additional_files.set("classes", classesNode);
            }
            isValidStructure(additional_files);
            return new SubmissionData(additional_files);
        }

        private static void isValidStructure(JsonNode node) {
            if (node == null || !node.isObject()) {
                throw new IllegalArgumentException("Die root JsonNode ist null oder ist keine ObjectNode");
            }

            // Prüfe "main" als String
            JsonNode mainNode = node.get("main");
            if (mainNode == null || !mainNode.isTextual()) {
                throw new IllegalArgumentException("Das field main ist null oder enthält keinen Text");
            }

            // Prüfe "input" als String
            JsonNode inputNode = node.get("input");
            if (inputNode == null || !inputNode.isTextual()) {
                throw new IllegalArgumentException("Das field input ist null oder enthält keinen Text");
            }

            // Prüfe "classes" als Objekt
            JsonNode classesNode = node.get("classes");
            if (classesNode == null || !classesNode.isObject()) {
                throw new IllegalArgumentException("Die classes JsonNode ist null oder ist keine ObjectNode");
            }

            // Hier "classes" geprüft ohne explizite Iteratoren:
            Map<String, JsonNode> classesMap = new HashMap<>();
            classesNode.fields().forEachRemaining(entry -> classesMap.put(entry.getKey(), entry.getValue()));
            int mainclasscounter = 0;

            for (String className : classesMap.keySet()) {
                if(className.equals(mainNode.asText())) mainclasscounter++;
                JsonNode codeNode = classesMap.get(className);
                if (codeNode == null || !codeNode.isTextual()) {
                    throw new IllegalArgumentException("Das field "+className+" ist null oder enthält keinen Text");
                }
            }
            switch (mainclasscounter) {
                case 0:
                    throw new IllegalArgumentException("Die Json Struktur enthält die angegebene Main Klasse nicht");
                case 1:
                    return;
                default:
                    throw new IllegalArgumentException("Die Json Struktur enthält die angegebene Main Klasse mehr als einmal");
            }
        }
    }
}
