package thws.fiw.de.java_backend.config;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ResourceLoader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import thws.fiw.de.java_backend.model.Exercise;
import thws.fiw.de.java_backend.model.Lesson;
import thws.fiw.de.java_backend.service.ExerciseService;
import thws.fiw.de.java_backend.service.LessonService;

@RestController
public class DataInitializer {

    private final LessonService lessonService;
    private final ResourceLoader resourceLoader;
    private final ExerciseService exerciseService;

    private static final List<String> importErrors = new ArrayList<>();

    @Autowired
    public DataInitializer(LessonService lessonService, ResourceLoader resourceLoader, ExerciseService exerciseService) {
        this.lessonService = lessonService;
        this.resourceLoader = resourceLoader;
        this.exerciseService = exerciseService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void runAfterStartup() throws Exception {
        if (!lessonService.getAllLessons().isEmpty()) {
            return;
        }

        org.springframework.core.io.Resource[] lessonFiles = org.springframework.core.io.support.ResourcePatternUtils
                .getResourcePatternResolver(resourceLoader)
                .getResources("classpath:lessons/*.xml");

        org.springframework.core.io.Resource[] exerciseFiles = org.springframework.core.io.support.ResourcePatternUtils
                .getResourcePatternResolver(resourceLoader)
                .getResources("classpath:exercise/*.xml");

        System.out.println("Gefundene Lektionen-Dateien: " + lessonFiles.length);
        for (org.springframework.core.io.Resource file : lessonFiles) {
            try {
                Lesson lesson = parseXmlLesson(file.getInputStream());
                lesson.setCreatedAt(java.time.LocalDateTime.now());
                lesson.setUpdatedAt(java.time.LocalDateTime.now());
                lessonService.createLesson(lesson);
            } catch (Exception e) {
                String msg = "Fehler beim Import von " + file.getFilename() + ": " + e.getMessage();
                importErrors.add(msg);
                System.out.println(msg);
            }
        }

        System.out.println("Gefundene Exercise-Dateien: " + exerciseFiles.length);
        for (org.springframework.core.io.Resource file : exerciseFiles) {
            try {
                List<Exercise> importedExercises = parseXmlExercises(file.getInputStream());
                Lesson lesson = getLessonForExerciseFile(file);
                if (importedExercises != null) {
                    for (Exercise ex : importedExercises) {
                        if (lesson != null) {
                            ex.setLesson(lesson);
                        }
                        exerciseService.saveExercise(ex);
                    }
                }
            } catch (Exception e) {
                String msg = "Exercise-XML nicht valide oder Fehler beim Import: " + file.getFilename() + "\nFehler: " + e.getMessage();
                importErrors.add(msg);
                System.err.println(msg);
            }
        }
    }

    @GetMapping("/api/lessons/import-errors")
    public List<String> getImportErrors() {
        return java.util.Collections.unmodifiableList(importErrors);
    }

    private Lesson parseXmlLesson(InputStream inputStream) throws Exception {
        javax.xml.validation.SchemaFactory schemaFactory = javax.xml.validation.SchemaFactory.newInstance(javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI);
        javax.xml.validation.Schema schema = schemaFactory.newSchema(new java.io.File("src/main/resources/lesson.xsd"));

        jakarta.xml.bind.JAXBContext context = jakarta.xml.bind.JAXBContext.newInstance(thws.fiw.de.java_backend.model.Lesson.class);
        jakarta.xml.bind.Unmarshaller unmarshaller = context.createUnmarshaller();
        unmarshaller.setSchema(schema);

        Lesson lesson = (Lesson) unmarshaller.unmarshal(inputStream);
        return lesson;
    }

    private List<Exercise> parseXmlExercises(InputStream inputStream) throws Exception {
        javax.xml.validation.SchemaFactory schemaFactory = javax.xml.validation.SchemaFactory.newInstance(javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI);
        javax.xml.validation.Schema schema = schemaFactory.newSchema(new java.io.File("src/main/resources/exercise.xsd"));

        jakarta.xml.bind.JAXBContext context = jakarta.xml.bind.JAXBContext.newInstance(thws.fiw.de.java_backend.model.ExercisesWrapper.class, Exercise.class);
        jakarta.xml.bind.Unmarshaller unmarshaller = context.createUnmarshaller();
        unmarshaller.setSchema(schema);

        thws.fiw.de.java_backend.model.ExercisesWrapper wrapper = (thws.fiw.de.java_backend.model.ExercisesWrapper) unmarshaller.unmarshal(inputStream);
        if (wrapper.getExercises() == null) {
            return new ArrayList<>();
        }
        return wrapper.getExercises();
    }

    private Lesson getLessonForExerciseFile(org.springframework.core.io.Resource file) {
        try (InputStream is2 = file.getInputStream()) {
            jakarta.xml.bind.JAXBContext context = jakarta.xml.bind.JAXBContext.newInstance(thws.fiw.de.java_backend.model.ExercisesWrapper.class);
            jakarta.xml.bind.Unmarshaller unmarshaller = context.createUnmarshaller();
            thws.fiw.de.java_backend.model.ExercisesWrapper wrapper = (thws.fiw.de.java_backend.model.ExercisesWrapper) unmarshaller.unmarshal(is2);
            String lessonIdStr = wrapper.getLessonId();
            if (lessonIdStr != null) {
                try {
                    Long lessonId = Long.parseLong(lessonIdStr);
                    return lessonService.getLessonById(lessonId).orElse(null);
                } catch (NumberFormatException ignore) {
                }
            }
        } catch (Exception e) {
        }
        return null;
    }
}
