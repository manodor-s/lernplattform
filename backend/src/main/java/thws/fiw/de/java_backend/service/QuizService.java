package thws.fiw.de.java_backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import thws.fiw.de.java_backend.model.Answer;
import thws.fiw.de.java_backend.model.Lesson;
import thws.fiw.de.java_backend.model.Question;
import thws.fiw.de.java_backend.model.Quiz;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.model.UserQuestionAnswer;
import thws.fiw.de.java_backend.repository.AnswerRepository;
import thws.fiw.de.java_backend.repository.LessonRepository;
import thws.fiw.de.java_backend.repository.QuestionRepository;
import thws.fiw.de.java_backend.repository.QuizRepository;
import thws.fiw.de.java_backend.repository.UserQuestionAnswerRepository;
import thws.fiw.de.java_backend.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final LessonRepository lessonRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;
    private final UserQuestionAnswerRepository userQuestionAnswerRepository;

    @Autowired
    public QuizService(
            QuizRepository quizRepository,
            LessonRepository lessonRepository,
            QuestionRepository questionRepository,
            AnswerRepository answerRepository,
            UserRepository userRepository,
            UserQuestionAnswerRepository userQuestionAnswerRepository) {
        this.quizRepository = quizRepository;
        this.lessonRepository = lessonRepository;
        this.questionRepository = questionRepository;
        this.answerRepository = answerRepository;
        this.userRepository = userRepository;
        this.userQuestionAnswerRepository = userQuestionAnswerRepository;
    }

    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public List<Quiz> getQuizzesByLesson(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .map(quizRepository::findByLesson)
                .orElse(List.of());
    }

    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }

    public Quiz createQuiz(Quiz quiz, Long lessonId) {
        Optional<Lesson> lesson = lessonRepository.findById(lessonId);
        lesson.ifPresent(quiz::setLesson);

        linkQuizRelations(quiz);
        quiz.setCreatedAt(LocalDateTime.now());
        quiz.setUpdatedAt(LocalDateTime.now());
        return quizRepository.save(quiz);
    }

    public Optional<Quiz> updateQuiz(Long id, Quiz quizDetails) {
        return quizRepository.findById(id).map(quiz -> {
            quiz.setQuestions(quizDetails.getQuestions());
            linkQuizRelations(quiz);
            quiz.setUpdatedAt(LocalDateTime.now());

            return quizRepository.save(quiz);
        });
    }

    public boolean deleteQuiz(Long id) {
        return quizRepository.findById(id).map(quiz -> {
            quizRepository.delete(quiz);
            return true;
        }).orElse(false);
    }

    public boolean checkQuizAnswer(Long quizId, Long questionId, Long answerId) {
        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return false;
        }
        Question question = questionOpt.get();
        if (!question.getQuiz().getId().equals(quizId)) {
            return false;
        }

        Optional<Answer> answerOpt = answerRepository.findById(answerId);
        if (answerOpt.isEmpty()) {
            return false;
        }
        Answer answer = answerOpt.get();
        if (!answer.getQuestion().getId().equals(questionId)) {
            return false;
        }

        return answer.isCorrect();
    }

    public boolean recordQuizAnswer(Long quizId, Long questionId, Long answerId, Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }

        Optional<Question> questionOpt = questionRepository.findById(questionId);
        if (questionOpt.isEmpty()) {
            return false;
        }
        Question question = questionOpt.get();
        if (!question.getQuiz().getId().equals(quizId)) {
            return false;
        }

        Optional<Answer> answerOpt = answerRepository.findById(answerId);
        if (answerOpt.isEmpty()) {
            return false;
        }
        Answer answer = answerOpt.get();
        if (!answer.getQuestion().getId().equals(questionId)) {
            return false;
        }

        int nextAttempt = userQuestionAnswerRepository
                .findTopByUser_IdAndQuestion_IdOrderByAttemptNumberDesc(userId, questionId)
                .map(previous -> previous.getAttemptNumber() + 1)
                .orElse(1);

        UserQuestionAnswer userAnswer = new UserQuestionAnswer();
        userAnswer.setUser(userOpt.get());
        userAnswer.setQuestion(question);
        userAnswer.setAnswer(answer);
        userAnswer.setCorrect(answer.isCorrect());
        userAnswer.setAttemptNumber(nextAttempt);
        userQuestionAnswerRepository.save(userAnswer);
        return answer.isCorrect();
    }

    private void linkQuizRelations(Quiz quiz) {
        if (quiz.getQuestions() == null) {
            return;
        }
        for (Question question : quiz.getQuestions()) {
            question.setQuiz(quiz);
            if (question.getAnswers() == null) {
                continue;
            }
            for (Answer answer : question.getAnswers()) {
                answer.setQuestion(question);
            }
        }
    }
}
