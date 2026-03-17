package thws.fiw.de.java_backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import thws.fiw.de.java_backend.model.ExecutionResult;
import thws.fiw.de.java_backend.model.Exercise;
import thws.fiw.de.java_backend.model.Hint;
import thws.fiw.de.java_backend.model.SubmissionData;
import thws.fiw.de.java_backend.model.SubmissionResponse;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.model.UserExerciseAnswer;
import thws.fiw.de.java_backend.repository.ExerciseRepository;
import thws.fiw.de.java_backend.repository.UserExerciseAnswerRepository;
import thws.fiw.de.java_backend.repository.UserRepository;

@Service
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final Judge0Service judge0Service;
    private final UserRepository userRepository;
    private final UserExerciseAnswerRepository userExerciseAnswerRepository;

    @Autowired
    public ExerciseService(ExerciseRepository exerciseRepository, Judge0Service judge0Service,
            UserRepository userRepository, UserExerciseAnswerRepository userExerciseAnswerRepository) {
        this.exerciseRepository = exerciseRepository;
        this.judge0Service = judge0Service;
        this.userRepository = userRepository;
        this.userExerciseAnswerRepository = userExerciseAnswerRepository;
    }

    public List<Exercise> getAllExercises() {
        return exerciseRepository.findAll();
    }

    public Optional<Exercise> getExerciseById(Long id) {
        return exerciseRepository.findById(id);
    }

    public List<Exercise> getExercisesByLessonId(Long lessonId) {
        return exerciseRepository.findByLesson_Id(lessonId);
    }

    public Exercise saveExercise(Exercise exercise) {
        return exerciseRepository.save(exercise);
    }

    public Optional<Exercise> updateExercise(Long id, Exercise exerciseDetails) {
        return exerciseRepository.findById(id).map(new Function<Exercise, Exercise>() {
            @Override
            public Exercise apply(Exercise exercise) {
                exercise.setTitle(exerciseDetails.getTitle());
                exercise.setDescription(exerciseDetails.getDescription());
                exercise.setHints(exerciseDetails.getHints());
                linkExerciseRelations(exercise);

                return exerciseRepository.save(exercise);
            }
        });
    }

    private void linkExerciseRelations(Exercise exercise) {
        if (exercise.getHints() != null) {
            for (Hint hint : exercise.getHints()) {
                hint.setExercise(exercise);
            }
        }
    }

    public ExecutionResult runCode(Map<String, String> userCode, String main, String input) {
        SubmissionData.SDBuilder submissionConstruct = new SubmissionData.SDBuilder().setMain(main).setInput(input);
        for (String key : userCode.keySet()) {
            submissionConstruct = submissionConstruct.addClass(key, userCode.get(key));
        }
        SubmissionData submission = submissionConstruct.build();
        SubmissionResponse response = judge0Service.runDefault(submission);
        ExecutionResult result = new ExecutionResult();
        result.includeSubmissionResponseData(response);
        return result;
    }

    public ExecutionResult runTest(Map<String, String> userCode, Long exerciseId) {
        SubmissionData.SDBuilder submissionConstruct = new SubmissionData.SDBuilder().addMainClass("Testklasse", exerciseRepository.findById(exerciseId).get().getTestklasse());
        for (String key : userCode.keySet()) {
            submissionConstruct = submissionConstruct.addClass(key, userCode.get(key));
        }
        SubmissionData submission = submissionConstruct.build();
        SubmissionResponse response = judge0Service.runJunit(submission);
        ExecutionResult result = new ExecutionResult();
        result.includeSubmissionResponseData(response);
        return result;
    }

    private void recordExerciseAttempt(Long userId, Exercise exercise, String answerText, boolean correct) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return;
        }

        int nextAttempt = userExerciseAnswerRepository
                .findTopByUser_IdAndExercise_IdOrderByAttemptNumberDesc(userId, exercise.getId())
                .map(previous -> previous.getAttemptNumber() + 1)
                .orElse(1);

        UserExerciseAnswer attempt = new UserExerciseAnswer();
        attempt.setUser(userOpt.get());
        attempt.setExercise(exercise);
        attempt.setAnswerText(answerText == null ? "" : answerText);
        attempt.setCorrect(correct);
        attempt.setAttemptNumber(nextAttempt);
        userExerciseAnswerRepository.save(attempt);
    }

    public boolean deleteExercise(Long id) {
        return exerciseRepository.findById(id).map(exercise -> {
            exerciseRepository.delete(exercise);
            return true;
        }).orElse(false);
    }

}
