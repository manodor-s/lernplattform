package thws.fiw.de.java_backend.service;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import thws.fiw.de.java_backend.model.Lesson;
import thws.fiw.de.java_backend.repository.LessonRepository;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;

    @Autowired
    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<Lesson> getAllLessons() {
        return lessonRepository.findAllByOrderByMetaOrdinalAsc();
    }

    public Optional<Lesson> getLessonById(Long id) {
        return lessonRepository.findById(id);
    }

    public Lesson createLesson(Lesson lesson) {
        return lessonRepository.save(lesson);
    }

    public Optional<Lesson> updateLesson(Long id, Lesson lessonDetails) {
        return lessonRepository.findById(id).map(lesson -> {
            if (lesson.getMeta() != null && lessonDetails.getMeta() != null) {
                lesson.getMeta().setTitle(lessonDetails.getMeta().getTitle());
                lesson.getMeta().setDescription(lessonDetails.getMeta().getDescription());
                lesson.getMeta().setOrdinal(lessonDetails.getMeta().getOrdinal());
            }
            if (lessonDetails.getSections() != null) {
                lesson.setSections(lessonDetails.getSections());
            }
            return lessonRepository.save(lesson);
        });
    }

    public boolean deleteLesson(Long id) {
        return lessonRepository.findById(id).map(lesson -> {
            lessonRepository.delete(lesson);
            return true;
        }).orElse(false);
    }

    public List<Lesson> getAllLessonsFromXml() {
        List<Lesson> lessons = new ArrayList<>();
        try {
            ClassLoader classLoader = getClass().getClassLoader();
            URL dirUrl = classLoader.getResource("lessons");
            if (dirUrl == null) {
                return lessons;
            }

            JAXBContext context = JAXBContext.newInstance(Lesson.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();

            File dir = new File(dirUrl.toURI());
            File[] files = dir.listFiles((d, name) -> name.endsWith(".xml"));
            if (files != null) {
                for (File file : files) {
                    Lesson lesson = (Lesson) unmarshaller.unmarshal(file);
                    lessons.add(lesson);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lessons;
    }
}
