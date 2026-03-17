package thws.fiw.de.java_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import thws.fiw.de.java_backend.model.SubmissionData;
import thws.fiw.de.java_backend.model.SubmissionResponse;
import thws.fiw.de.java_backend.repository.ExerciseRepository;

@SpringBootTest
class Judge0ServiceTest {

    @Autowired
    Judge0Service judge0Service;
    @Autowired
    ExerciseRepository exerciseRepository;

    Map<String, String> classes = Map.of(
        "Calculator", """ 
        import java.util.Scanner;

        public class Calculator {
            public int add(int a, int b) {
                return a + b;
            }
        }""",
        "CalculatorTest", """
        import org.junit.jupiter.api.Test;
        import static org.junit.jupiter.api.Assertions.*;

        public class CalculatorTest {

            @Test
            public void testAdd() {
                Calculator calc = new Calculator();
                int result = calc.add(2, 3);
                assertEquals(5, result);
            }
        }""",
        "Scannerr","""
        import java.util.Scanner;
        public class Scannerr{
            public static void main(String[] args){
                Scanner s1 = new Scanner(System.in);
                String input = "";
                input = s1.nextLine();
                System.out.println("1:"+input);
                input = s1.nextLine();
                System.out.println("2:"+input);
            }
        }""",
        "Testklasse","import static org.junit.jupiter.api.Assertions.assertEquals;\nimport org.junit.jupiter.api.AfterEach;\nimport org.junit.jupiter.api.BeforeEach;\nimport org.junit.jupiter.api.Test;\n\nimport java.io.ByteArrayOutputStream;\nimport java.io.PrintStream;\n\npublic class Testklasse {\n\n    private final ByteArrayOutputStream ausgabe = new ByteArrayOutputStream();\n    private final PrintStream originalOut = System.out;\n\n    @BeforeEach\n    public void setUpStreams() {\n        System.setOut(new PrintStream(ausgabe));\n    }\n\n    @AfterEach\n    public void restoreStreams() {\n        System.setOut(originalOut);\n    }\n\n    @Test\n    public void testKonsolenAusgabe() {\n        // Aufruf deiner Methode, die etwas ausgibt\n        new Hauptklasse().hallo();\n\n        // Erwarteter String\n        String erwartet = \"hallo\";\n\n        // Ausgabe abfangen und vergleichen\n        assertEquals(erwartet, ausgabe.toString().trim());\n    }\n}\n",
        "Hauptklasse","public class Hauptklasse{\n    public void hallo(){\n        System.out.print(\"hallo\");\n    }\n}\n"
    );

	@Test
	void testTestCode(){
        System.out.println("Running Test: testTestCode");
        String mainClassName = "CalculatorTest";
        SubmissionData submission = new SubmissionData.SDBuilder()
                                                        .addMainClass(mainClassName, classes.get(mainClassName))
                                                        .addClass("Calculator", classes.get("Calculator"))
                                                        .build();
        SubmissionResponse response = judge0Service.runJunit(submission);
        response.print();
        assertEquals(0, response.success());
    }

    @Test
	void testScannerbehaviour(){
        System.out.println("Running Test: testScannerBehaviour");
        String mainClassName = "Testklasse";
        SubmissionData submission = new SubmissionData.SDBuilder()
                                                        .addMainClass(mainClassName, classes.get(mainClassName))
                                                        .addClass("Hauptklasse", classes.get("Hauptklasse"))
                                                        .build();
        SubmissionResponse response = judge0Service.runJunit(submission);
        response.print();
        assertEquals(0, response.success());    }

    @Test
    void testSystemOutRead(){
        System.out.println("Running Test: testSystemOutRead");
        String mainClassName = "Scannerr";
        String input="hallo1\nhallo2";
        SubmissionData submission = new SubmissionData.SDBuilder()
                                                        .addMainClass(mainClassName, classes.get(mainClassName))
                                                        .setInput(input)
                                                        .build();
        SubmissionResponse response = judge0Service.runDefault(submission);
        response.print();
        assertEquals(0, response.success());
    }

    @Test
    void testExerciseClasses(){
        System.out.println("Running Test: testExerciseClasses");
        for (long id : exerciseRepository.findIdsWhereSolutionklasseNotTodo()){
            System.out.println("Running exercise:"+id);
            SubmissionData submission = new SubmissionData.SDBuilder()
                                                        .addMainClass("Testklasse", exerciseRepository.findById(id).get().getTestklasse())
                                                        .addClass("Main", exerciseRepository.findById(id).get().getSolutionklasse())
                                                        .build();
            SubmissionResponse response = judge0Service.runJunit(submission);
            response.print();
            assertEquals(0, response.success());
        }
    }
}
