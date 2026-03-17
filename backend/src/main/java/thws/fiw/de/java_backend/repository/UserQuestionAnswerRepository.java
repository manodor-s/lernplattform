package thws.fiw.de.java_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import thws.fiw.de.java_backend.model.UserQuestionAnswer;
import java.util.Optional;

public interface UserQuestionAnswerRepository extends JpaRepository<UserQuestionAnswer, Long> {
    Optional<UserQuestionAnswer> findTopByUser_IdAndQuestion_IdOrderByAttemptNumberDesc(Long userId, Long questionId);
}
