package thws.fiw.de.java_backend.model;

public class TestCaseResult {

    private final String testName;
    private final boolean passed;

    public TestCaseResult(String testName, boolean passed) {
        this.testName = testName;
        this.passed = passed;
    }

    public String getTestName() {
        return testName;
    }

    public boolean isPassed() {
        return passed;
    }
}
