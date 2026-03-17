package thws.fiw.de.java_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import thws.fiw.de.java_backend.model.UserExerciseAnswer;
import java.util.Optional;

@Repository
public interface UserExerciseAnswerRepository extends JpaRepository<UserExerciseAnswer, Long> {

    Optional<UserExerciseAnswer> findTopByUser_IdAndExercise_IdOrderByAttemptNumberDesc(Long userId, Long exerciseId);
}
