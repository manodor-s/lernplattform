package thws.fiw.de.java_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import thws.fiw.de.java_backend.model.Quiz;
import thws.fiw.de.java_backend.service.QuizService;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {
    
    private final QuizService quizService;
    
    @Autowired
    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }
    
    @GetMapping
    public ResponseEntity<List<Quiz>> getAllQuizzes() {
        List<Quiz> quizzes = quizService.getAllQuizzes();
        return new ResponseEntity<>(quizzes, HttpStatus.OK);
    }
    
    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<List<Quiz>> getQuizzesByLesson(@PathVariable Long lessonId) {
        List<Quiz> quizzes = quizService.getQuizzesByLesson(lessonId);
        return new ResponseEntity<>(quizzes, HttpStatus.OK);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        return quizService.getQuizById(id)
                .map(quiz -> new ResponseEntity<>(quiz, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @PostMapping("/lesson/{lessonId}")
    public ResponseEntity<Quiz> createQuiz(@RequestBody Quiz quiz, @PathVariable Long lessonId) {
        Quiz newQuiz = quizService.createQuiz(quiz, lessonId);
        return new ResponseEntity<>(newQuiz, HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Quiz> updateQuiz(@PathVariable Long id, @RequestBody Quiz quiz) {
        return quizService.updateQuiz(id, quiz)
                .map(updatedQuiz -> new ResponseEntity<>(updatedQuiz, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        boolean deleted = quizService.deleteQuiz(id);
        return deleted ? 
                new ResponseEntity<>(HttpStatus.NO_CONTENT) : 
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    
    @PostMapping("/{id}/check")
    public ResponseEntity<Map<String, Boolean>> checkAnswer(@PathVariable Long id, @RequestBody Map<String, Long> answerData) {
        Long questionId = answerData.get("questionId");
        Long answerId = answerData.get("answerId");
        Long userId = answerData.get("userId");
        if (questionId == null || answerId == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        boolean correct = userId == null
                ? quizService.checkQuizAnswer(id, questionId, answerId)
                : quizService.recordQuizAnswer(id, questionId, answerId, userId);
        return new ResponseEntity<>(Map.of("correct", correct), HttpStatus.OK);
    }
}
