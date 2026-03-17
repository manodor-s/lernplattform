package thws.fiw.de.java_backend.model;
import java.util.Collections;
import java.util.List;

public class ExecutionResult {

    private int success;// 0: keine Fehler -> stdout ausgeben, 1: compilation error -> compilationOutput ausgeben, 2: Runtime error -> stderr ausgeben, 3: tests failed -> stdout ausgeben
    private String stdout;
    private String stderr;
    private String compilationOutput;
    private String output;
    private List<TestCaseResult> testCaseResults;

    public void includeSubmissionResponseData(SubmissionResponse response) {
        this.compilationOutput = response.compile_output();
        this.stdout = response.stdout();
        this.stderr = response.stderr();
        this.success = response.success();
        this.testCaseResults = response.testCaseResults();
        switch (this.success) {
            case 1:
                this.output = this.compilationOutput;
                break;
            case 2:
                this.output = this.stderr;
                break;
            default:
                this.output = this.stdout;
                break;
        }
    }

    public int isSuccess() {
        return success;
    }

    public boolean getSuccess() {
        return success == 0;
    }

    public void setSuccess(int success) {
        this.success = success;
    }

    public List<TestCaseResult> getTestCaseResults() {
        return Collections.unmodifiableList(testCaseResults);
    }

    public String getStdout() {
        return stdout;
    }

    public void setStdout(String stdout) {
        this.stdout = stdout;
    }

    public String getStderr() {
        return stderr;
    }

    public void setStderr(String stderr) {
        this.stderr = stderr;
    }

    public String getCompilationOutput() {
        return compilationOutput;
    }

    public void setCompilationOutput(String compilationOutput) {
        this.compilationOutput = compilationOutput;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }
}
