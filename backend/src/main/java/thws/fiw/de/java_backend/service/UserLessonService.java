package thws.fiw.de.java_backend.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import thws.fiw.de.java_backend.model.Lesson;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.model.UserLesson;
import thws.fiw.de.java_backend.model.UserLessonId;
import thws.fiw.de.java_backend.repository.LessonRepository;
import thws.fiw.de.java_backend.repository.UserLessonRepository;

@Service
public class UserLessonService {

    private final UserLessonRepository userLessonRepository;
    private final LessonRepository lessonRepository;

    public UserLessonService(UserLessonRepository userLessonRepository, LessonRepository lessonRepository) {
        this.userLessonRepository = userLessonRepository;
        this.lessonRepository = lessonRepository;
    }

    public boolean getFinishedStatus(Long userId, Long lessonId) {
        if (userId == null || lessonId == null) {
            return false;
        }
        return userLessonRepository.findById(new UserLessonId(userId, lessonId))
                .map(UserLesson::isFinished)
                .orElse(false);
    }

    public Optional<UserLesson> setFinished(User user, Long lessonId, boolean finished) {
        if (user == null || user.getId() == null || lessonId == null) {
            return Optional.empty();
        }

        Optional<Lesson> lessonOpt = lessonRepository.findById(lessonId);
        if (lessonOpt.isEmpty()) {
            return Optional.empty();
        }

        UserLessonId id = new UserLessonId(user.getId(), lessonId);
        UserLesson userLesson = userLessonRepository.findById(id).orElseGet(() -> {
            UserLesson fresh = new UserLesson();
            fresh.setUser(user);
            fresh.setLesson(lessonOpt.get());
            return fresh;
        });

        userLesson.setFinished(finished);
        return Optional.of(userLessonRepository.save(userLesson));
    }
}
