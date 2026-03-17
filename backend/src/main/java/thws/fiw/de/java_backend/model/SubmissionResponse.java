package thws.fiw.de.java_backend.model;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;

public class SubmissionResponse {
    private final String stdout;
    private final String stderr;
    private final String compile_output;
    private final int success;// 0: keine Fehler -> stdout ausgeben, 1: compilation error -> compile_output ausgeben, 2: Runtime error -> stderr ausgeben, 3: tests failed -> stdout ausgeben
    private final List<TestCaseResult> testCaseResults = new ArrayList<>();

    private static final Pattern TEST_RESULT_PATTERN = Pattern.compile("^Test\\s+(\\S+)\\s+(PASSED|FAILED)\\s*$");

    public SubmissionResponse(JsonNode response){
        stdout = decode(response, "stdout");
        stderr = decode(response, "stderr");
        compile_output = decode(response, "compile_output");
        parseTestCaseResults(stdout);
        if(!compile_output.isBlank()){
            success = 1;
        }else if(!stderr.isBlank()){
            success = 2;
        }else if(testsFailed()){
            success = 3;
        }else{
            success = 0;
        }

    }

    private String decode(JsonNode response, String field){
        JsonNode valueNode = response.get(field);
        if (valueNode == null || valueNode.isNull()) {
            return "";
        }
        String value = valueNode.asText();
        if ("null".equals(value) || value.isBlank()) {
            return "";
        }
        return new String(Base64.getDecoder().decode(response.get(field).asText().stripTrailing().replaceAll("\n", "")), java.nio.charset.StandardCharsets.UTF_8);
    }

    private boolean testsFailed(){
        String pattern = "\\[\\s*(\\d+)\\s+tests failed\\s*\\]";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(stdout);

        if (m.find()) {
            int failedTests = Integer.parseInt(m.group(1));
            return failedTests > 0;
        }
        return false;
    }

    public void print(){
        System.out.println("success: "+success+"\nstdout: "+stdout+"\nstderr: "+stderr+"\ncompile_output: "+compile_output);
    }

     public int success(){
        return success;
    }

    public String stdout(){
        return stdout;
    }

    public String stderr(){
        return stderr;
    }

    public String compile_output(){
        return compile_output;
    }

    public List<TestCaseResult> testCaseResults(){
        return testCaseResults;
    }

    private void parseTestCaseResults(String stdout) {
        testCaseResults.clear();
        if (stdout == null || stdout.isBlank()) {
            return;
        }
        String[] lines = stdout.split("\\R");
        for (String line : lines) {
            Matcher matcher = TEST_RESULT_PATTERN.matcher(line.trim());
            if (!matcher.matches()) {
                continue;
            }
            String testName = matcher.group(1);
            boolean passed = "PASSED".equalsIgnoreCase(matcher.group(2));
            testCaseResults.add(new TestCaseResult(testName, passed));
        }
    }

}
