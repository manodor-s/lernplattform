package thws.fiw.de.java_backend.service;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import thws.fiw.de.java_backend.model.Exercise;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.model.UserExercise;
import thws.fiw.de.java_backend.model.UserExerciseAnswer;
import thws.fiw.de.java_backend.model.UserExerciseId;
import thws.fiw.de.java_backend.repository.ExerciseRepository;
import thws.fiw.de.java_backend.repository.UserExerciseAnswerRepository;
import thws.fiw.de.java_backend.repository.UserExerciseRepository;

@Service
public class UserExerciseService {

    private final UserExerciseRepository userExerciseRepository;
    private final UserExerciseAnswerRepository userExerciseAnswerRepository;
    private final ExerciseRepository exerciseRepository;
    private final ObjectMapper objectMapper;

    public UserExerciseService(UserExerciseRepository userExerciseRepository,
                               UserExerciseAnswerRepository userExerciseAnswerRepository,
                               ExerciseRepository exerciseRepository,
                               ObjectMapper objectMapper) {
        this.userExerciseRepository = userExerciseRepository;
        this.userExerciseAnswerRepository = userExerciseAnswerRepository;
        this.exerciseRepository = exerciseRepository;
        this.objectMapper = objectMapper;
    }

    public Optional<UserExerciseStatus> getStatus(User user, Long exerciseId) {
        if (user == null || user.getId() == null || exerciseId == null) {
            return Optional.empty();
        }

        boolean finished = userExerciseRepository.findById(new UserExerciseId(user.getId(), exerciseId))
                .map(UserExercise::isFinished)
                .orElse(false);

        Map<String, String> answerCode = userExerciseAnswerRepository
                .findTopByUser_IdAndExercise_IdOrderByAttemptNumberDesc(user.getId(), exerciseId)
                .map(UserExerciseAnswer::getAnswerText)
                .map(this::deserializeCode)
                .orElse(Collections.emptyMap());

        return Optional.of(new UserExerciseStatus(exerciseId, finished, answerCode));
    }

    public void recordAttempt(User user, Exercise exercise, Map<String, String> code, boolean correct) {
        if (user == null || user.getId() == null || exercise == null || exercise.getId() == null) {
            return;
        }

        String answerText = serializeCode(code);
        int nextAttempt = userExerciseAnswerRepository
                .findTopByUser_IdAndExercise_IdOrderByAttemptNumberDesc(user.getId(), exercise.getId())
                .map(previous -> previous.getAttemptNumber() + 1)
                .orElse(1);

        UserExerciseAnswer attempt = new UserExerciseAnswer();
        attempt.setUser(user);
        attempt.setExercise(exercise);
        attempt.setAnswerText(answerText);
        attempt.setCorrect(correct);
        attempt.setAttemptNumber(nextAttempt);
        userExerciseAnswerRepository.save(attempt);

        if (correct) {
            UserExerciseId id = new UserExerciseId(user.getId(), exercise.getId());
            UserExercise userExercise = userExerciseRepository.findById(id).orElseGet(() -> {
                UserExercise fresh = new UserExercise();
                fresh.setUser(user);
                fresh.setExercise(exercise);
                return fresh;
            });
            userExercise.setFinished(true);
            userExerciseRepository.save(userExercise);
        }
    }

    public Optional<Exercise> findExercise(Long exerciseId) {
        if (exerciseId == null) {
            return Optional.empty();
        }
        return exerciseRepository.findById(exerciseId);
    }

    private String serializeCode(Map<String, String> code) {
        if (code == null || code.isEmpty()) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(code);
        } catch (Exception e) {
            return "{}";
        }
    }

    private Map<String, String> deserializeCode(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    public static class UserExerciseStatus {
        private final Long exerciseId;
        private final boolean finished;
        private final Map<String, String> answerCode;

        public UserExerciseStatus(Long exerciseId, boolean finished, Map<String, String> answerCode) {
            this.exerciseId = exerciseId;
            this.finished = finished;
            this.answerCode = answerCode;
        }

        public Long getExerciseId() {
            return exerciseId;
        }

        public boolean isFinished() {
            return finished;
        }

        public Map<String, String> getAnswerCode() {
            return answerCode;
        }
    }
}
