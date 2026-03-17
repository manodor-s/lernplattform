package thws.fiw.de.java_backend.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import thws.fiw.de.java_backend.model.ExecutionResult;
import thws.fiw.de.java_backend.model.Exercise;
import thws.fiw.de.java_backend.model.Hint;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.repository.UserRepository;
import thws.fiw.de.java_backend.service.ExerciseService;
import thws.fiw.de.java_backend.service.UserExerciseService;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final UserExerciseService userExerciseService;
    private final UserRepository userRepository;

    @Autowired
    public ExerciseController(ExerciseService exerciseService,
            UserExerciseService userExerciseService,
            UserRepository userRepository) {
        this.exerciseService = exerciseService;
        this.userExerciseService = userExerciseService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Exercise>> getAllExercises() {
        List<Exercise> exercises = exerciseService.getAllExercises();
        return ResponseEntity.ok(exercises);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Exercise> getExerciseById(@PathVariable Long id) {
        return exerciseService.getExerciseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/by-lesson/{lessonId}")
    public ResponseEntity<List<Exercise>> getExercisesByLesson(@PathVariable Long lessonId) {
        try {
            List<Exercise> filtered = exerciseService.getExercisesByLessonId(lessonId);
            return ResponseEntity.ok(filtered);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Exercise> updateExercise(@PathVariable Long id, @RequestBody Exercise exercise) {
        return exerciseService.updateExercise(id, exercise)
                .map(updatedExercise -> new ResponseEntity<>(updatedExercise, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExercise(@PathVariable Long id) {
        boolean deleted = exerciseService.deleteExercise(id);
        return deleted
                ? new ResponseEntity<>(HttpStatus.NO_CONTENT)
                : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/{id}/test")
    public ResponseEntity<ExecutionResult> testCode(
            @PathVariable Long id,
            @RequestBody Map<String, Object> requestBody,
            HttpSession session) {

        @SuppressWarnings("unchecked")
        Map<String, String> userCode = (Map<String, String>) requestBody.get("code");
        ExecutionResult result = exerciseService.runTest(userCode, id);

        Optional<User> userOpt = resolveUser(session);
        if (userOpt.isPresent()) {
            userExerciseService.findExercise(id).ifPresent(exercise -> {
                boolean correct = result.getSuccess();
                userExerciseService.recordAttempt(userOpt.get(), exercise, userCode, correct);
            });
        }

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping("/run")
    public ResponseEntity<ExecutionResult> runCode(
            @RequestBody Map<String, Object> requestBody,
            HttpSession session) {

        @SuppressWarnings("unchecked")
        Map<String, String> userCode = (Map<String, String>) requestBody.get("code");
        String mainClass = (String) requestBody.get("mainClass");
        String input = (String) requestBody.getOrDefault("input", "");
        ExecutionResult result = exerciseService.runCode(userCode, mainClass, input);

        Optional<User> userOpt = resolveUser(session);
        if (userOpt.isPresent() && requestBody.get("exerciseId") instanceof Number) {
            Long exerciseId = ((Number) requestBody.get("exerciseId")).longValue();
            userExerciseService.findExercise(exerciseId).ifPresent(exercise -> {
                userExerciseService.recordAttempt(userOpt.get(), exercise, userCode, false);
            });
        }

        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @GetMapping("/{id}/hint/{hintIndex}")
    public ResponseEntity<String> getHint(@PathVariable Long id, @PathVariable int hintIndex) {
        return exerciseService.getExerciseById(id)
                .map(exercise -> {
                    List<Hint> hints = exercise.getHints();
                    if (hints == null || hintIndex < 0 || hintIndex >= hints.size()) {
                        return new ResponseEntity<String>("Kein Hinweis verfuegbar", HttpStatus.BAD_REQUEST);
                    }
                    return new ResponseEntity<>(hints.get(hintIndex).getText(), HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    private Optional<User> resolveUser(HttpSession session) {
        if (session == null) {
            return Optional.empty();
        }
        Object userIdObj = session.getAttribute("userId");
        if (!(userIdObj instanceof Long)) {
            return Optional.empty();
        }
        Long userId = (Long) userIdObj;
        return userRepository.findById(userId);
    }
}
