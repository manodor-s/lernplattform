package thws.fiw.de.java_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import thws.fiw.de.java_backend.model.UserQuiz;
import thws.fiw.de.java_backend.model.UserQuizId;

@Repository
public interface UserQuizRepository extends JpaRepository<UserQuiz, UserQuizId> {
}
